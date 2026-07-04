package ai.maxclicks.errors;

import java.util.Map;

/** 401 Unauthorized: the API key is missing or invalid. */
public class MaxclicksAuthenticationException extends MaxclicksApiException {

    public MaxclicksAuthenticationException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
