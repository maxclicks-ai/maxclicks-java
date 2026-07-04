package ai.maxclicks.errors;

import java.util.Map;

/** 429 Too Many Requests: the per-key rate limit was exceeded. */
public class MaxclicksRateLimitException extends MaxclicksApiException {

    private final Long retryAfterMs;

    public MaxclicksRateLimitException(
            String message,
            int status,
            String code,
            String type,
            Map<String, String> headers,
            Object raw,
            Long retryAfterMs) {
        super(message, status, code, type, headers, raw);
        this.retryAfterMs = retryAfterMs;
    }

    /** Milliseconds to wait before retrying, parsed from the {@code Retry-After} header, or {@code null}. */
    public Long retryAfterMs() {
        return retryAfterMs;
    }
}
