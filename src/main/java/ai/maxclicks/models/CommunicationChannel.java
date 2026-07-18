package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** A channel a contact can be communicated through. Only {@code email} is supported today. */
public enum CommunicationChannel {
    EMAIL("email");

    private final String wire;

    CommunicationChannel(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static CommunicationChannel fromWire(String value) {
        for (CommunicationChannel channel : values()) {
            if (channel.wire.equals(value)) return channel;
        }
        throw new IllegalArgumentException("Unknown communication channel: " + value);
    }
}
