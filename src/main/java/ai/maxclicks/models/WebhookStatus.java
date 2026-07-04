package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The delivery state of a webhook. */
public enum WebhookStatus {
    LIVE("live"),
    PAUSED("paused"),
    CIRCUIT_BREAKER("circuit breaker");

    private final String wire;

    WebhookStatus(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static WebhookStatus fromWire(String value) {
        for (WebhookStatus status : values()) {
            if (status.wire.equals(value)) return status;
        }
        throw new IllegalArgumentException("Unknown webhook status: " + value);
    }
}
