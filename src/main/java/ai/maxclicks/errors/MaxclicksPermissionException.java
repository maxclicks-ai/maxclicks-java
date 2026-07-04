package ai.maxclicks.errors;

import java.util.Map;

/** 403 Forbidden: the key is valid but lacks permission (or the space is out of scope). */
public class MaxclicksPermissionException extends MaxclicksApiException {

    public MaxclicksPermissionException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
