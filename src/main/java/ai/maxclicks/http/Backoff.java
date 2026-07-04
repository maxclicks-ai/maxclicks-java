package ai.maxclicks.http;

import java.time.Instant;
import java.util.function.DoubleSupplier;

/** Retry timing: {@code Retry-After} parsing, jittered backoff, retryable statuses. */
public final class Backoff {

    private static final long BASE_MS = 500;
    private static final long CAP_MS = 8_000;

    private Backoff() {}

    /**
     * Parses a {@code Retry-After} header into milliseconds. Accepts a delay in
     * seconds and an HTTP date. Returns {@code null} when absent or unparseable.
     */
    public static Long parseRetryAfterMs(String headerValue, long nowMs) {
        if (headerValue == null) return null;
        String trimmed = headerValue.trim();
        if (trimmed.isEmpty()) return null;
        try {
            double seconds = Double.parseDouble(trimmed);
            return Math.max(0L, (long) (seconds * 1000));
        } catch (NumberFormatException ignored) {
            // Fall through to date parsing.
        }
        try {
            long epochMs = Instant.from(java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME.parse(trimmed))
                    .toEpochMilli();
            return Math.max(0L, epochMs - nowMs);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /** Full-jitter exponential backoff for a 0-based attempt, in milliseconds. */
    public static long backoffDelayMs(int attempt, DoubleSupplier random) {
        long exponential = Math.min(CAP_MS, BASE_MS * (1L << Math.min(attempt, 20)));
        return (long) Math.floor(exponential * random.getAsDouble());
    }

    /** Whether an HTTP status should be retried (rate limit and server errors). */
    public static boolean isRetryableStatus(int status) {
        return status == 429 || status >= 500;
    }
}
