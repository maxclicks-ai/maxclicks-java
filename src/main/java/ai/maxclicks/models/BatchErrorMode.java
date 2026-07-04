package ai.maxclicks.models;

/** How a batch event fire handles invalid items. */
public enum BatchErrorMode {
    /** Validate every item and report each outcome (default). */
    CONTINUE("continue"),
    /** Stop at the first invalid item. */
    ABORT("abort");

    private final String wire;

    BatchErrorMode(String wire) {
        this.wire = wire;
    }

    public String wire() {
        return wire;
    }
}
