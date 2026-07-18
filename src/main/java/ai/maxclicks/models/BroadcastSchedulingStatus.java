package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** A broadcast's scheduling state. Only ever changed through {@code broadcasts.send}. */
public enum BroadcastSchedulingStatus {
    NONE("none"),
    DRAFT("draft"),
    SEND_NOW("send now"),
    SEND_AT("send at");

    private final String wire;

    BroadcastSchedulingStatus(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static BroadcastSchedulingStatus fromWire(String value) {
        for (BroadcastSchedulingStatus status : values()) {
            if (status.wire.equals(value)) return status;
        }
        throw new IllegalArgumentException("Unknown broadcast scheduling status: " + value);
    }
}
