package ai.maxclicks.errors;

import java.util.Map;

/** 409 Conflict: the write conflicts with an existing resource. */
public class MaxclicksConflictException extends MaxclicksApiException {

    public MaxclicksConflictException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
