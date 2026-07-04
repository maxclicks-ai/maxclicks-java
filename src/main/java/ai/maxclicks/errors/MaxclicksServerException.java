package ai.maxclicks.errors;

import java.util.Map;

/** 5xx: the API failed to process a valid request. */
public class MaxclicksServerException extends MaxclicksApiException {

    public MaxclicksServerException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
