package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One property of a data representation. {@code record} properties reference records
 * from a schema; {@code json} properties are plain JSON values described by a JSON
 * schema. On input, {@code schema} accepts a schema id or slug; responses always echo
 * the slug. Build with {@link #recordProperty} or {@link #jsonProperty}.
 */
public record DataRepresentationProperty(
        String key,
        String type,
        String schema,
        Boolean isArray,
        Map<String, Object> jsonSchema,
        String description) {

    /** A property referencing one record from a schema (by id or slug). */
    public static DataRepresentationProperty recordProperty(String key, String schema) {
        return new DataRepresentationProperty(key, "record", schema, false, null, null);
    }

    /** A property referencing records from a schema (by id or slug). */
    public static DataRepresentationProperty recordProperty(
            String key, String schema, boolean isArray, String description) {
        return new DataRepresentationProperty(key, "record", schema, isArray, null, description);
    }

    /** A plain JSON value described by a simplified JSON schema. */
    public static DataRepresentationProperty jsonProperty(String key, Map<String, Object> jsonSchema) {
        return new DataRepresentationProperty(key, "json", null, null, jsonSchema, null);
    }

    /** A plain JSON value described by a simplified JSON schema, with a description. */
    public static DataRepresentationProperty jsonProperty(
            String key, Map<String, Object> jsonSchema, String description) {
        return new DataRepresentationProperty(key, "json", null, null, jsonSchema, description);
    }

    /** The request-body shape, with only the keys relevant to this property variant. */
    public Map<String, Object> toBody() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("key", key);
        map.put("type", type);
        if (schema != null) map.put("schema", schema);
        if (isArray != null) map.put("isArray", isArray);
        if (jsonSchema != null) map.put("jsonSchema", jsonSchema);
        if (description != null) map.put("description", description);
        return map;
    }
}
