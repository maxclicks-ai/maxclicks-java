package ai.maxclicks.errors;

import java.util.Map;

/** 400 Bad Request: the request was malformed or failed validation. */
public class MaxclicksBadRequestException extends MaxclicksApiException {

    public MaxclicksBadRequestException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
