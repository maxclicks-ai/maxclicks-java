package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Base for records and events, which are flat objects carrying arbitrary custom
 * attribute keys alongside their known fields. Every property is preserved in the
 * backing map, so unknown/custom keys are never lost; typed accessors read known
 * fields from that same map.
 */
public abstract class OpenObject {

    private final Map<String, Object> fields = new LinkedHashMap<>();

    @JsonAnySetter
    void put(String key, Object value) {
        fields.put(key, value);
    }

    @JsonAnyGetter
    Map<String, Object> jsonFields() {
        return fields;
    }

    /** An unmodifiable view of every property, known and custom. */
    public Map<String, Object> fields() {
        return Collections.unmodifiableMap(fields);
    }

    /** The raw value for a key, or {@code null} if absent. */
    public Object get(String key) {
        return fields.get(key);
    }

    /** The value for a key as a {@link String}, or {@code null}. */
    public String getString(String key) {
        Object value = fields.get(key);
        return value == null ? null : value.toString();
    }

    /** The value for a key as a {@link Boolean}, or {@code null}. */
    public Boolean getBoolean(String key) {
        Object value = fields.get(key);
        return value instanceof Boolean bool ? bool : null;
    }

    /** The value for a key as a {@link Number}, or {@code null}. */
    public Number getNumber(String key) {
        Object value = fields.get(key);
        return value instanceof Number number ? number : null;
    }

    /** The value for a key as a list, or an empty list if absent/not a list. */
    @SuppressWarnings("unchecked")
    public List<Object> getList(String key) {
        Object value = fields.get(key);
        return value instanceof List<?> list ? (List<Object>) list : List.of();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + fields;
    }
}
