package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for updating a sender. At least one field must be set. Only the set fields are sent. */
public final class SenderUpdateParams {

    private final Map<String, Object> body;

    private SenderUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link SenderUpdateParams}. */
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

        public Builder code(String code) {
            body.put("code", code);
            return this;
        }

        public Builder domainId(String domainId) {
            body.put("domainId", domainId);
            return this;
        }

        public SenderUpdateParams build() {
            return new SenderUpdateParams(body);
        }
    }
}
