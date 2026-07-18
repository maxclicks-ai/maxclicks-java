package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for updating a schema. Only the set fields are sent. {@code type} and
 * {@code slug} are immutable and cannot be updated.
 */
public final class SchemaUpdateParams {

    private final Map<String, Object> body;

    private SchemaUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link SchemaUpdateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder() {}

        public Builder name(String name) {
            body.put("name", name);
            return this;
        }

        public Builder namePlural(String namePlural) {
            body.put("namePlural", namePlural);
            return this;
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public SchemaUpdateParams build() {
            return new SchemaUpdateParams(body);
        }
    }
}
