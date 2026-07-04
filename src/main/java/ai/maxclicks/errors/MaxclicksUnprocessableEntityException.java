package ai.maxclicks.errors;

import java.util.Map;

/** 422 Unprocessable Entity: a batch aborted on the first invalid item. */
public class MaxclicksUnprocessableEntityException extends MaxclicksApiException {

    public MaxclicksUnprocessableEntityException(
            String message, int status, String code, String type, Map<String, String> headers, Object raw) {
        super(message, status, code, type, headers, raw);
    }
}
