package ai.maxclicks;

/** Context passed to the {@link OnWarning} callback for a warning-bearing call. */
public record WarningContext(String method, String path) {}
