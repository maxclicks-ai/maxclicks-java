package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for creating a broadcast. Build with {@link #builder(String)}, passing a contact
 * schema id or slug. Use {@link BroadcastAudienceInput} for the audience and
 * {@link BroadcastContentInput} for inline content.
 */
public final class BroadcastCreateParams {

    private final Map<String, Object> body;

    private BroadcastCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    /**
     * @param contactSchema a contact schema id or slug
     */
    public static Builder builder(String contactSchema) {
        return new Builder(contactSchema);
    }

    /** Fluent builder for {@link BroadcastCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String contactSchema) {
            body.put("contactSchema", contactSchema);
        }

        public Builder name(String name) {
            body.put("name", name);
            return this;
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        /** When to send, for a scheduled broadcast. */
        public Builder scheduledFor(String scheduledFor) {
            body.put("scheduledFor", scheduledFor);
            return this;
        }

        /** The audience. Build with {@link BroadcastAudienceInput}. Defaults server-side to {@code all}. */
        public Builder audience(Map<String, Object> audience) {
            body.put("audience", audience);
            return this;
        }

        /** Optional inline raw email content. */
        public Builder content(BroadcastContentInput content) {
            body.put("content", content.toBody());
            return this;
        }

        public BroadcastCreateParams build() {
            return new BroadcastCreateParams(body);
        }
    }
}
