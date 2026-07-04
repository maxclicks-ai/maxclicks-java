package ai.maxclicks.errors;

import java.util.Map;

/** 404 Not Found: the referenced resource does not exist in the caller's space. */
public class MaxclicksNotFoundException extends MaxclicksApiException {

    public MaxclicksNotFoundException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
