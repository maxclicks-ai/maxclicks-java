package ai.maxclicks.http;

import java.time.Duration;
import java.util.Map;

/** A fully-formed HTTP request handed to a {@link Transport}. */
public record TransportRequest(
        String method,
        String url,
        Map<String, String> headers,
        String body,
        Duration timeout) {}
