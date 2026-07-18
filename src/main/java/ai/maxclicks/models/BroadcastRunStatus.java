package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The delivery status of a single broadcast run (one recipient contact). */
public enum BroadcastRunStatus {
    SENT("sent"),
    FAILED("failed"),
    PENDING("pending");

    private final String wire;

    BroadcastRunStatus(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static BroadcastRunStatus fromWire(String value) {
        for (BroadcastRunStatus status : values()) {
            if (status.wire.equals(value)) return status;
        }
        throw new IllegalArgumentException("Unknown broadcast run status: " + value);
    }
}
