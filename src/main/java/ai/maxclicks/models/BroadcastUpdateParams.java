package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for updating a broadcast. At least one field must be set. Only
 * {@code name}/{@code description}/{@code audience}/{@code scheduledFor} are updatable, and only
 * before sending has started.
 */
public final class BroadcastUpdateParams {

    private final Map<String, Object> body;

    private BroadcastUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link BroadcastUpdateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder() {}

        public Builder name(String name) {
            body.put("name", name);
            return this;
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        /** The audience. Build with {@link BroadcastAudienceInput}. */
        public Builder audience(Map<String, Object> audience) {
            body.put("audience", audience);
            return this;
        }

        public Builder scheduledFor(String scheduledFor) {
            body.put("scheduledFor", scheduledFor);
            return this;
        }

        public BroadcastUpdateParams build() {
            return new BroadcastUpdateParams(body);
        }
    }
}
