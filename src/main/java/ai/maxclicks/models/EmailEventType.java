package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** An email lifecycle event type, used to scope {@code email event} webhooks. */
public enum EmailEventType {
    SCHEDULED("scheduled"),
    SENDING_FAILED("sending failed"),
    SENT("sent"),
    REJECTED("rejected"),
    UNSUBSCRIBED("unsubscribed"),
    BOUNCED("bounced"),
    COMPLAINED("complained"),
    DELIVERED("delivered"),
    OPENED("opened"),
    CLICKED("clicked"),
    DELIVERY_DELAYED("delivery delayed");

    private final String wire;

    EmailEventType(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static EmailEventType fromWire(String value) {
        for (EmailEventType type : values()) {
            if (type.wire.equals(value)) return type;
        }
        throw new IllegalArgumentException("Unknown email event type: " + value);
    }
}
