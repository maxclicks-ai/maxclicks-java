package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * The reason an identifier is on the suppression list, as returned on read. Only
 * {@code MANUAL} and {@code LEGAL} can be created or removed through the API; the
 * rest are system-applied (bounce, complaint, unsubscribe) and read-only. To create
 * a suppression use {@link SuppressionCreateReason}.
 */
public enum SuppressionReason {
    MANUAL("manual"),
    LEGAL("legal"),
    UNSUBSCRIBED("unsubscribed"),
    HARD_BOUNCE("hard_bounce"),
    SOFT_BOUNCE_CONSECUTIVE("soft_bounce_consecutive"),
    SPAM_COMPLAINT("spam_complaint");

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
