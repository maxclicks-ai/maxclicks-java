package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for creating a schema. Build with
 * {@link #builder(SchemaType, String, String, String)}.
 */
public final class SchemaCreateParams {

    private final Map<String, Object> body;

    private SchemaCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(SchemaType type, String name, String namePlural, String slug) {
        return new Builder(type, name, namePlural, slug);
    }

    /** Fluent builder for {@link SchemaCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(SchemaType type, String name, String namePlural, String slug) {
            body.put("type", type.wire());
            body.put("name", name);
            body.put("namePlural", namePlural);
            body.put("slug", slug);
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public SchemaCreateParams build() {
            return new SchemaCreateParams(body);
        }
    }
}
