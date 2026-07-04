package ai.maxclicks.errors;

/**
 * Raised for programmer or configuration errors detected before any request is
 * sent (for example, calling an authenticated endpoint with no API key).
 */
public class MaxclicksConfigurationException extends MaxclicksException {

    public MaxclicksConfigurationException(String message, String code) {
        super(message, code);
    }
}
