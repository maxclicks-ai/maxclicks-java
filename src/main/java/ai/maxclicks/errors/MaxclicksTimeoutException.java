package ai.maxclicks.errors;

/** Raised when a request exceeds the configured timeout or is aborted. */
public class MaxclicksTimeoutException extends MaxclicksConnectionException {

    public MaxclicksTimeoutException(String message, String code, Throwable cause) {
        super(message, code, cause);
    }
}
