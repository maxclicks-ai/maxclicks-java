package ai.maxclicks.errors;

/** Raised when the request never got a response (DNS, TCP, TLS, socket reset). */
public class MaxclicksConnectionException extends MaxclicksException {

    public MaxclicksConnectionException(String message, String code, Throwable cause) {
        super(message, null, code, null, null, null, cause);
    }
}
