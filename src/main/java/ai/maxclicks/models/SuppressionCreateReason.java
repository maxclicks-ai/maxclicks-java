package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The reason an identifier may be suppressed through the API. Only these two can be created or removed. */
public enum SuppressionCreateReason {
    MANUAL("manual"),
    LEGAL("legal");

    private final String wire;

    SuppressionCreateReason(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static SuppressionCreateReason fromWire(String value) {
        for (SuppressionCreateReason reason : values()) {
            if (reason.wire.equals(value)) return reason;
        }
        throw new IllegalArgumentException("Unknown suppression create reason: " + value);
    }
}
