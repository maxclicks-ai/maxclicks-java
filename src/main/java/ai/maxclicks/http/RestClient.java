package ai.maxclicks.http;

import ai.maxclicks.MaxclicksConfig;
import ai.maxclicks.OnWarning;
import ai.maxclicks.RawCursorPage;
import ai.maxclicks.RawPage;
import ai.maxclicks.Version;
import ai.maxclicks.WarningContext;
import ai.maxclicks.errors.MaxclicksApiException;
import ai.maxclicks.errors.MaxclicksConfigurationException;
import ai.maxclicks.errors.MaxclicksConnectionException;
import ai.maxclicks.errors.MaxclicksRateLimitException;
import ai.maxclicks.errors.MaxclicksTimeoutException;
import ai.maxclicks.models.CursorPagination;
import ai.maxclicks.models.Pagination;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleSupplier;
import java.util.function.LongSupplier;

/** The retrying, envelope-aware HTTP engine shared by every resource. */
public final class RestClient {

    private final MaxclicksConfig config;
    private final Sleeper sleeper;
    private final DoubleSupplier random;
    private final LongSupplier now;

    public RestClient(MaxclicksConfig config) {
        this(config, milliseconds -> Thread.sleep(milliseconds), Math::random, System::currentTimeMillis);
    }

    /** Test seam constructor with deterministic sleep, jitter, and clock. */
    public RestClient(MaxclicksConfig config, Sleeper sleeper, DoubleSupplier random, LongSupplier now) {
        this.config = config;
        this.sleeper = sleeper;
        this.random = random;
        this.now = now;
    }

    private record ParsedResponse(int status, Map<String, String> headers, JsonNode bodyJson, String bodyText, String url) {}

    /** Sends a request expecting the {@code {data}} envelope and returns the unwrapped payload. */
    public <T> T request(RequestSpec spec, JavaType type) {
        ParsedResponse parsed = send(spec);
        collectWarnings(parsed, spec);
        JsonNode data = unwrapData(parsed.bodyJson());
        if (data == null || data.isNull()) return null;
        return Json.convert(data, type);
    }

    public <T> T request(RequestSpec spec, Class<T> type) {
        return request(spec, Json.type(type));
    }

    /** Sends a request expecting the {@code {data, pagination}} envelope. */
    public <T> RawPage<T> requestPage(RequestSpec spec, Class<T> element) {
        ParsedResponse parsed = send(spec);
        List<String> warnings = collectWarnings(parsed, spec);
        JsonNode body = parsed.bodyJson();

        List<T> data = new ArrayList<>();
        Pagination pagination = new Pagination(0, 0, 0, false);
        if (body != null && body.isObject()) {
            JsonNode dataNode = body.get("data");
            if (dataNode != null && dataNode.isArray()) {
                data = Json.convert(dataNode, Json.listType(element));
            }
            JsonNode paginationNode = body.get("pagination");
            if (paginationNode != null && paginationNode.isObject()) {
                pagination = Json.convert(paginationNode, Json.type(Pagination.class));
            } else {
                pagination = new Pagination(0, 0, data.size(), false);
            }
        }
        return new RawPage<>(data, pagination, warnings);
    }

    /** Sends a request expecting the cursor-paginated {@code {data, pagination}} envelope. */
    public <T> RawCursorPage<T> requestCursorPage(RequestSpec spec, Class<T> element) {
        ParsedResponse parsed = send(spec);
        List<String> warnings = collectWarnings(parsed, spec);
        JsonNode body = parsed.bodyJson();

        List<T> data = new ArrayList<>();
        CursorPagination pagination = new CursorPagination(0, null, false);
        if (body != null && body.isObject()) {
            JsonNode dataNode = body.get("data");
            if (dataNode != null && dataNode.isArray()) {
                data = Json.convert(dataNode, Json.listType(element));
            }
            JsonNode paginationNode = body.get("pagination");
            if (paginationNode != null && paginationNode.isObject()) {
                pagination = Json.convert(paginationNode, Json.type(CursorPagination.class));
            } else {
                pagination = new CursorPagination(data.size(), null, false);
            }
        }
        return new RawCursorPage<>(data, pagination, warnings);
    }

    /** Sends a request whose successful body is ignored (empty-body endpoints). */
    public void requestVoid(RequestSpec spec) {
        ParsedResponse parsed = send(spec);
        collectWarnings(parsed, spec);
    }

    /**
     * Sends a request that ends at a redirect, returning the final landing URL and
     * status. Works both when the transport follows the redirect (the final URL is
     * reported) and when it returns the {@code 3xx} directly (the {@code Location}
     * header is used).
     */
    public RedirectOutcome requestRedirect(RequestSpec spec) {
        ParsedResponse parsed = send(spec);
        collectWarnings(parsed, spec);
        String location = parsed.headers().get("location");
        String landed = location != null && !location.isEmpty()
                ? location
                : (parsed.url() == null || parsed.url().isEmpty() ? null : parsed.url());
        return new RedirectOutcome(parsed.status(), landed);
    }

    /** Bare status + final URL for a redirect-terminating call. */
    public record RedirectOutcome(int status, String redirectUrl) {}

    private JsonNode unwrapData(JsonNode body) {
        if (body != null && body.isObject() && body.has("data")) return body.get("data");
        return body;
    }

    private List<String> collectWarnings(ParsedResponse parsed, RequestSpec spec) {
        List<String> warnings = null;
        JsonNode body = parsed.bodyJson();
        if (body != null && body.isObject()) {
            JsonNode warningsNode = body.get("warnings");
            if (warningsNode != null && warningsNode.isArray()) {
                List<String> collected = new ArrayList<>();
                warningsNode.forEach(node -> {
                    if (node.isTextual()) collected.add(node.asText());
                });
                if (!collected.isEmpty()) warnings = collected;
            }
        }
        if (warnings == null) warnings = decodeWarningHeader(parsed.headers().get("maxclicks-warning-message"));
        OnWarning callback = config.onWarning();
        if (warnings != null && callback != null) {
            callback.onWarning(warnings, new WarningContext(spec.method(), spec.path()));
        }
        return warnings;
    }

    private static List<String> decodeWarningHeader(String value) {
        if (value == null || value.isEmpty()) return null;
        String decoded;
        try {
            decoded = URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException error) {
            decoded = value;
        }
        List<String> lines = new ArrayList<>();
        for (String line : decoded.split("\n")) {
            if (!line.isEmpty()) lines.add(line);
        }
        return lines.isEmpty() ? null : lines;
    }

    private String buildUrl(RequestSpec spec) {
        StringBuilder url = new StringBuilder(config.baseUrl()).append(spec.path());
        Map<String, Object> query = spec.query();
        if (query.isEmpty()) return url.toString();
        StringBuilder queryString = new StringBuilder();
        for (Map.Entry<String, Object> entry : query.entrySet()) {
            Object value = entry.getValue();
            if (value == null) continue;
            if (value instanceof Iterable<?> iterable) {
                for (Object item : iterable) {
                    if (item != null) appendQuery(queryString, entry.getKey(), item.toString());
                }
            } else {
                appendQuery(queryString, entry.getKey(), value.toString());
            }
        }
        if (queryString.length() > 0) url.append('?').append(queryString);
        return url.toString();
    }

    private static void appendQuery(StringBuilder builder, String key, String value) {
        if (builder.length() > 0) builder.append('&');
        builder.append(Uris.encodeQueryComponent(key)).append('=').append(Uris.encodeQueryComponent(value));
    }

    private Map<String, String> buildHeaders(RequestSpec spec) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Accept", "application/json");
        headers.put("User-Agent", "maxclicks-java/" + Version.VALUE);
        headers.put("X-Maxclicks-Client", "maxclicks-java/" + Version.VALUE);
        if (config.defaultHeaders() != null) headers.putAll(config.defaultHeaders());
        if (spec.auth()) {
            if (config.apiKey() == null || config.apiKey().isEmpty()) {
                throw new MaxclicksConfigurationException(
                        "No API key configured. Pass apiKey to Maxclicks.builder() or set the MAXCLICKS_API_KEY environment variable.",
                        "no_api_key");
            }
            headers.put("Authorization", "Bearer " + config.apiKey());
        }
        if (spec.idempotencyKey() != null) headers.put("Idempotency-Key", spec.idempotencyKey());
        if (spec.formBody() != null) {
            headers.put("Content-Type", "application/x-www-form-urlencoded");
        } else if (spec.body() != null) {
            headers.put("Content-Type", "application/json");
        }
        return headers;
    }

    private String buildPayload(RequestSpec spec) {
        if (spec.formBody() != null) {
            StringBuilder builder = new StringBuilder();
            for (Map.Entry<String, String> entry : spec.formBody().entrySet()) {
                if (builder.length() > 0) builder.append('&');
                builder.append(Uris.encodeQueryComponent(entry.getKey()))
                        .append('=')
                        .append(Uris.encodeQueryComponent(entry.getValue()));
            }
            return builder.toString();
        }
        if (spec.body() != null) return Json.stringify(spec.body());
        return null;
    }

    private static final Set<String> READ_ONLY_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    /**
     * Whether replaying this request can duplicate a side effect. Reads never can. A
     * write can only be replayed safely when it carries an {@code Idempotency-Key},
     * because that is what lets the server collapse the replay onto the original.
     */
    private static boolean isReplaySafe(RequestSpec spec) {
        return READ_ONLY_METHODS.contains(spec.method().toUpperCase(Locale.ROOT)) || spec.idempotencyKey() != null;
    }

    private ParsedResponse send(RequestSpec spec) {
        String url = buildUrl(spec);
        Map<String, String> headers = buildHeaders(spec);
        String payload = buildPayload(spec);
        Duration timeout = config.timeout();
        boolean replaySafe = isReplaySafe(spec);

        int attempt = 0;
        while (true) {
            ParsedResponse parsed;
            try {
                TransportResponse response =
                        config.transport().send(new TransportRequest(spec.method(), url, headers, payload, timeout));
                parsed = parse(response);
            } catch (IOException | InterruptedException error) {
                MaxclicksConnectionException transportError = classifyTransportError(error);
                // Nothing was observed, so a keyless write may already have been applied
                // server-side: retrying it could send the same email or create the same
                // record twice. Only replay-safe requests get another attempt.
                if (replaySafe && attempt < config.maxRetries()) {
                    sleepFor(Backoff.backoffDelayMs(attempt, random));
                    attempt++;
                    continue;
                }
                throw transportError;
            }

            boolean ok = (parsed.status() >= 200 && parsed.status() < 300)
                    || spec.acceptStatuses().contains(parsed.status());
            if (ok) return parsed;

            MaxclicksApiException apiError = ParseError.fromResponse(
                    parsed.status(), parsed.bodyJson(), parsed.bodyText(), parsed.headers(), rawBody(parsed), now.getAsLong());
            if (Backoff.isRetryableStatus(parsed.status(), replaySafe) && attempt < config.maxRetries()) {
                Long retryAfterMs =
                        apiError instanceof MaxclicksRateLimitException rate ? rate.retryAfterMs() : null;
                sleepFor(retryAfterMs != null ? retryAfterMs : Backoff.backoffDelayMs(attempt, random));
                attempt++;
                continue;
            }
            throw apiError;
        }
    }

    private static Object rawBody(ParsedResponse parsed) {
        return parsed.bodyJson() != null ? parsed.bodyJson() : parsed.bodyText();
    }

    private ParsedResponse parse(TransportResponse response) {
        String contentType = response.headers().get("content-type");
        String text = response.body() == null ? "" : response.body();
        JsonNode json = null;
        String plainText = null;
        if (text.isEmpty()) {
            // No body.
        } else if (contentType != null && contentType.contains("text/") && !contentType.contains("json")) {
            plainText = text;
        } else {
            json = Json.parse(text);
            if (json == null) plainText = text;
        }
        return new ParsedResponse(response.status(), response.headers(), json, plainText, response.url());
    }

    private void sleepFor(long milliseconds) {
        try {
            sleeper.sleep(milliseconds);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new MaxclicksConnectionException("Retry sleep was interrupted.", "interrupted", error);
        }
    }

    private MaxclicksConnectionException classifyTransportError(Exception error) {
        if (error instanceof InterruptedException) {
            Thread.currentThread().interrupt();
            return new MaxclicksConnectionException("Request was interrupted.", "interrupted", error);
        }
        if (error instanceof java.net.http.HttpTimeoutException) {
            return new MaxclicksTimeoutException(
                    "Request timed out after " + config.timeout().toMillis() + "ms.", "timeout", error);
        }
        String message = error.getMessage();
        return new MaxclicksConnectionException(
                "Connection error" + (message != null ? ": " + message : "."), "connection_error", error);
    }
}
