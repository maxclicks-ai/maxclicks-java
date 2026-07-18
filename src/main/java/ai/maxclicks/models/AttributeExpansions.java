package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory for the recursive evaluated-attribute expansion map: which evaluated
 * attributes to compute before a record-typed data property is consumed, keyed by
 * evaluated attribute key and nested recursively for evaluated attributes that
 * themselves return records. An empty map computes no evaluated attributes.
 */
public final class AttributeExpansions {

    private AttributeExpansions() {}

    /** No expansions. */
    public static Map<String, Object> none() {
        return new LinkedHashMap<>();
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for a nested expansion map. */
    public static final class Builder {
        private final Map<String, Object> map = new LinkedHashMap<>();

        private Builder() {}

        /** Computes the evaluated attribute {@code key}, with no further nested expansions. */
        public Builder expand(String key) {
            map.put(key, new LinkedHashMap<>());
            return this;
        }

        /** Computes the evaluated attribute {@code key} and, recursively, its nested expansions. */
        public Builder expand(String key, Map<String, Object> nested) {
            map.put(key, nested);
            return this;
        }

        public Map<String, Object> build() {
            return map;
        }
    }
}
