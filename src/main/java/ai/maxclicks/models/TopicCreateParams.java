package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for creating a communication topic. Build with {@link #builder(String)}. */
public final class TopicCreateParams {

    private final Map<String, Object> body;

    private TopicCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    /** Fluent builder for {@link TopicCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String name) {
            body.put("name", name);
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public Builder color(BadgeColor color) {
            body.put("color", color.wire());
            return this;
        }

        /** Defaults to, and today only supports, {@code email}. */
        public Builder channel(CommunicationChannel channel) {
            body.put("channel", channel.wire());
            return this;
        }

        /** Private topics only appear in the contact preferences page for granted contacts. Defaults to {@code false}. */
        public Builder isPrivate(boolean isPrivate) {
            body.put("private", isPrivate);
            return this;
        }

        public TopicCreateParams build() {
            return new TopicCreateParams(body);
        }
    }
}
