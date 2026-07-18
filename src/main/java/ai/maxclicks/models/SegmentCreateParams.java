package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for creating a segment. Build with {@link #builder(String, String, String)}.
 * The {@code requirements} prompt drives AI generation of the filter condition.
 */
public final class SegmentCreateParams {

    private final Map<String, Object> body;

    private SegmentCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(String name, String contactSchema, String requirements) {
        return new Builder(name, contactSchema, requirements);
    }

    /** Fluent builder for {@link SegmentCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String name, String contactSchema, String requirements) {
            body.put("name", name);
            body.put("contactSchema", contactSchema);
            body.put("requirements", requirements);
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public SegmentCreateParams build() {
            return new SegmentCreateParams(body);
        }
    }
}
