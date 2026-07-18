package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for creating an API key. Build with {@link #builder()}. */
public final class ApiKeyCreateParams {

    private final Map<String, Object> body;

    private ApiKeyCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link ApiKeyCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder() {}

        /** A human-readable label for the key. */
        public Builder name(String name) {
            body.put("name", name);
            return this;
        }

        public ApiKeyCreateParams build() {
            return new ApiKeyCreateParams(body);
        }
    }
}
