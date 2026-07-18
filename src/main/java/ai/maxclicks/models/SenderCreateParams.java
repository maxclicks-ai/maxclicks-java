package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for creating a sender. Build with {@link #builder(String, String, String)}. */
public final class SenderCreateParams {

    private final Map<String, Object> body;

    private SenderCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(String name, String code, String domainId) {
        return new Builder(name, code, domainId);
    }

    /** Fluent builder for {@link SenderCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String name, String code, String domainId) {
            body.put("name", name);
            body.put("code", code);
            body.put("domainId", domainId);
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public SenderCreateParams build() {
            return new SenderCreateParams(body);
        }
    }
}
