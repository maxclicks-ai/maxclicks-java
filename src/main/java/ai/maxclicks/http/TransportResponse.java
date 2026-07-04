package ai.maxclicks.http;

import java.util.Map;

/**
 * The raw result of a {@link Transport} call.
 *
 * @param status  the HTTP status code
 * @param headers response headers with lower-cased keys
 * @param body    the response body as text (may be empty)
 * @param url     the final URL after any redirects were followed
 */
public record TransportResponse(int status, Map<String, String> headers, String body, String url) {}
