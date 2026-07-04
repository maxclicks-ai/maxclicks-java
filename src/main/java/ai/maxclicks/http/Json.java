package ai.maxclicks.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

/** Shared, pre-configured Jackson entry point used across the SDK. */
public final class Json {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
            .build();

    private Json() {}

    /** The configured {@link ObjectMapper}. Records are supported natively. */
    public static ObjectMapper mapper() {
        return MAPPER;
    }

    /** Serializes any value to a JSON string. */
    public static String stringify(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException error) {
            throw new IllegalArgumentException("Failed to serialize request body to JSON.", error);
        }
    }

    /** Parses a JSON string to a tree, or returns {@code null} for empty/invalid input. */
    public static JsonNode parse(String text) {
        if (text == null || text.isEmpty()) return null;
        try {
            return MAPPER.readTree(text);
        } catch (JsonProcessingException error) {
            return null;
        }
    }

    /** Converts a JSON tree into a typed value. */
    public static <T> T convert(JsonNode node, JavaType type) {
        return MAPPER.convertValue(node, type);
    }

    /** Builds a {@link JavaType} for a plain class. */
    public static JavaType type(Class<?> clazz) {
        return MAPPER.getTypeFactory().constructType(clazz);
    }

    /** Builds a {@link JavaType} for a {@code List<element>}. */
    public static JavaType listType(Class<?> element) {
        return MAPPER.getTypeFactory().constructCollectionType(java.util.List.class, element);
    }
}
