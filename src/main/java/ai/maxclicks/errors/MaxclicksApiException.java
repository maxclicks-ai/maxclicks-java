package ai.maxclicks.errors;

import java.util.Map;

/** Base class for every error produced from an HTTP error response (status &gt;= 400). */
public class MaxclicksApiException extends MaxclicksException {

    public MaxclicksApiException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw, null);
    }

    /** The HTTP status code, guaranteed non-null for API errors. */
    public int statusCode() {
        Integer status = status();
        return status == null ? 0 : status;
    }
}
