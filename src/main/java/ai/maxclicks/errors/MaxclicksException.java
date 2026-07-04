package ai.maxclicks.errors;

import java.util.Map;

/**
 * Base class for every error thrown by the SDK. Catch this to handle any SDK
 * failure; catch a subclass to handle a specific failure mode. Unchecked so it
 * never has to appear in a {@code throws} clause.
 */
public class MaxclicksException extends RuntimeException {

    private final Integer status;
    private final String code;
    private final String type;
    private final transient Map<String, String> headers;
    private final transient Object raw;

    public MaxclicksException(
            String message,
            Integer status,
            String code,
            String type,
            Map<String, String> headers,
            Object raw,
            Throwable cause) {
        super(message, cause);
        this.status = status;
        this.code = code;
        this.type = type;
        this.headers = headers;
        this.raw = raw;
    }

    public MaxclicksException(String message, String code) {
        this(message, null, code, null, null, null, null);
    }

    /** HTTP status code, when the failure came from an HTTP response; otherwise {@code null}. */
    public Integer status() {
        return status;
    }

    /** Stable machine-readable error code (for example {@code schema_not_found}), or {@code null}. */
    public String code() {
        return code;
    }

    /** Coarse error category from the API ({@code invalid_request_error} / {@code api_error}), or {@code null}. */
    public String type() {
        return type;
    }

    /** Response headers, when available; otherwise {@code null}. */
    public Map<String, String> headers() {
        return headers;
    }

    /** The raw parsed response body (or transport cause), for debugging. */
    public Object raw() {
        return raw;
    }
}
