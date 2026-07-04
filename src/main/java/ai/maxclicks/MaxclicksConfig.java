package ai.maxclicks;

import ai.maxclicks.http.Transport;
import java.time.Duration;
import java.util.Map;

/** Fully resolved, validated configuration used by the HTTP client. */
public record MaxclicksConfig(
        String apiKey,
        String baseUrl,
        Duration timeout,
        int maxRetries,
        Transport transport,
        Map<String, String> defaultHeaders,
        OnWarning onWarning) {}
