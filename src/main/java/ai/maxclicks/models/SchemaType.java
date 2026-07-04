package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The kind of business record a schema describes. */
public enum SchemaType {
    CONTACT("contact"),
    OBJECT("object"),
    EVENT("event");

    private final String wire;

    SchemaType(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static SchemaType fromWire(String value) {
        for (SchemaType type : values()) {
            if (type.wire.equals(value)) return type;
        }
        throw new IllegalArgumentException("Unknown schema type: " + value);
    }
}
