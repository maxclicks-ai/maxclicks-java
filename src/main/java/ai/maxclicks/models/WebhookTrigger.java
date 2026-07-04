package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** What causes a webhook to fire. */
public enum WebhookTrigger {
    CONTACT_UPSERTED("contact upserted"),
    CONTACT_DELETED("contact deleted"),
    OBJECT_UPSERTED("object upserted"),
    OBJECT_DELETED("object deleted"),
    EVENT_FIRED("event fired"),
    EMAIL_EVENT("email event");

    private final String wire;

    WebhookTrigger(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static WebhookTrigger fromWire(String value) {
        for (WebhookTrigger trigger : values()) {
            if (trigger.wire.equals(value)) return trigger;
        }
        throw new IllegalArgumentException("Unknown webhook trigger: " + value);
    }
}
