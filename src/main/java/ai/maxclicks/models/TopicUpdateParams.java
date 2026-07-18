package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for updating a communication topic. Only the set fields are sent. {@code channel} is immutable. */
public final class TopicUpdateParams {

    private final Map<String, Object> body;

    private TopicUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link TopicUpdateParams}. */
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

        public Builder color(BadgeColor color) {
            body.put("color", color.wire());
            return this;
        }

        /** Private topics only appear in the contact preferences page for granted contacts. */
        public Builder isPrivate(boolean isPrivate) {
            body.put("private", isPrivate);
            return this;
        }

        public TopicUpdateParams build() {
            return new TopicUpdateParams(body);
        }
    }
}
