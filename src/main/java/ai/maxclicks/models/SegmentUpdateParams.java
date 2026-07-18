package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for updating a segment. At least one field must be provided. Supplying
 * {@code requirements} regenerates the condition (billed, {@code ai} rate bucket).
 * Only the set fields are sent.
 */
public final class SegmentUpdateParams {

    private final Map<String, Object> body;

    private SegmentUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link SegmentUpdateParams}. */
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

        /** Regenerates the condition via an AI call. */
        public Builder requirements(String requirements) {
            body.put("requirements", requirements);
            return this;
        }

        public SegmentUpdateParams build() {
            return new SegmentUpdateParams(body);
        }
    }
}
