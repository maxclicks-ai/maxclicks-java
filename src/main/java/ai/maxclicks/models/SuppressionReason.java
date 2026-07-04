package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The reason an identifier was added to the suppression list (via the API). */
public enum SuppressionReason {
    MANUAL("manual"),
    LEGAL("legal");

    private final String wire;

    SuppressionReason(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static SuppressionReason fromWire(String value) {
        for (SuppressionReason reason : values()) {
            if (reason.wire.equals(value)) return reason;
        }
        throw new IllegalArgumentException("Unknown suppression reason: " + value);
    }
}
