package ai.maxclicks.http;

import ai.maxclicks.errors.MaxclicksApiException;
import ai.maxclicks.errors.MaxclicksAuthenticationException;
import ai.maxclicks.errors.MaxclicksBadRequestException;
import ai.maxclicks.errors.MaxclicksConflictException;
import ai.maxclicks.errors.MaxclicksNotFoundException;
import ai.maxclicks.errors.MaxclicksPermissionException;
import ai.maxclicks.errors.MaxclicksRateLimitException;
import ai.maxclicks.errors.MaxclicksServerException;
import ai.maxclicks.errors.MaxclicksUnprocessableEntityException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

/** Maps an HTTP error response onto the correct {@link MaxclicksApiException} subclass. */
public final class ParseError {

    private ParseError() {}

    private record ApiErrorBody(String type, String code, String message) {}

    private static String defaultMessageForStatus(int status) {
        return switch (status) {
            case 400 -> "Bad request.";
            case 401 -> "Unauthorized.";
            case 403 -> "Forbidden.";
            case 404 -> "Not found.";
            case 409 -> "Conflict.";
            case 422 -> "Unprocessable entity.";
            case 429 -> "Rate limit exceeded, please try again later.";
            default -> status >= 500 ? "Internal server error." : "Request failed.";
        };
    }

    /**
     * Extracts the Stripe-shaped {@code {type, code, message}}. JSON bodies use the
     * {@code {error: {...}}} envelope; a plain-text body (as {@code workflows.trigger}
     * may return) is wrapped into the same shape.
     */
    private static ApiErrorBody extractApiErrorBody(JsonNode bodyJson, String bodyText) {
        if (bodyJson != null && bodyJson.has("error")) {
            JsonNode error = bodyJson.get("error");
            if (error != null && error.isObject() && error.hasNonNull("message")) {
                String type = error.hasNonNull("type") ? error.get("type").asText() : "api_error";
                String code = error.hasNonNull("code") ? error.get("code").asText() : null;
                return new ApiErrorBody(type, code, error.get("message").asText());
            }
        }
        if (bodyText != null) {
            String message = bodyText.trim();
            if (!message.isEmpty()) return new ApiErrorBody("invalid_request_error", null, message);
        }
        return null;
    }

    /** Builds the right exception for a non-2xx response. */
    public static MaxclicksApiException fromResponse(
            int status, JsonNode bodyJson, String bodyText, Map<String, String> headers, Object raw, long nowMs) {
        ApiErrorBody body = extractApiErrorBody(bodyJson, bodyText);
        String message = body != null ? body.message() : defaultMessageForStatus(status);
        String code = body != null ? body.code() : null;
        String type = body != null ? body.type() : null;

        return switch (status) {
            case 400 -> new MaxclicksBadRequestException(message, status, code, type, headers, raw);
            case 401 -> new MaxclicksAuthenticationException(message, status, code, type, headers, raw);
            case 403 -> new MaxclicksPermissionException(message, status, code, type, headers, raw);
            case 404 -> new MaxclicksNotFoundException(message, status, code, type, headers, raw);
            case 409 -> new MaxclicksConflictException(message, status, code, type, headers, raw);
            case 422 -> new MaxclicksUnprocessableEntityException(message, status, code, type, headers, raw);
            case 429 -> new MaxclicksRateLimitException(
                    message, status, code, type, headers, raw, Backoff.parseRetryAfterMs(headers.get("retry-after"), nowMs));
            default -> status >= 500
                    ? new MaxclicksServerException(message, status, code, type, headers, raw)
                    : new MaxclicksApiException(message, status, code, type, headers, raw);
        };
    }
}
