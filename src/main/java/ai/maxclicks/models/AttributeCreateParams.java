package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for creating a custom attribute. Provide EXACTLY ONE of a stored
 * definition or evaluated requirements: build a stored attribute with
 * {@link #stored(String, String, Map)}, or an AI-generated evaluated attribute with
 * {@link #evaluated(String, String, String)}.
 */
public final class AttributeCreateParams {

    private final Map<String, Object> body;

    private AttributeCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    /**
     * Starts building a stored attribute from a stored-attribute {@code definition}
     * map. The definition cannot be {@code evaluated}; use {@link #evaluated} for that.
     */
    public static Builder stored(String key, String label, Map<String, Object> definition) {
        return new Builder(key, label).definition(definition);
    }

    /**
     * Starts building an AI-generated evaluated attribute from a natural-language
     * {@code requirements} prompt (billed, {@code ai} rate bucket).
     */
    public static Builder evaluated(String key, String label, String requirements) {
        return new Builder(key, label).requirements(requirements);
    }

    /** Fluent builder for {@link AttributeCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String key, String label) {
            body.put("key", key);
            body.put("label", label);
        }

        private Builder definition(Map<String, Object> definition) {
            body.put("definition", definition);
            return this;
        }

        private Builder requirements(String requirements) {
            body.put("requirements", requirements);
            return this;
        }

        /** Optional human-readable description. */
        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public AttributeCreateParams build() {
            return new AttributeCreateParams(body);
        }
    }
}
