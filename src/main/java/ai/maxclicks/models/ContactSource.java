package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** How a contact record entered the platform. */
public enum ContactSource {
    IMPORT("import"),
    API("api"),
    FORM("form"),
    MANUAL("manual"),
    WORKFLOW("workflow"),
    INTEGRATION("integration");

    private final String wire;

    ContactSource(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static ContactSource fromWire(String value) {
        for (ContactSource source : values()) {
            if (source.wire.equals(value)) return source;
        }
        throw new IllegalArgumentException("Unknown contact source: " + value);
    }
}
