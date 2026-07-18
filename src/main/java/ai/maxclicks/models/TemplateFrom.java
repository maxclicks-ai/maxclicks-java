package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A sender: either a verified domain with a manual local part and display name, or
 * a saved sender profile. Build with {@link #domain(String, String)} /
 * {@link #domain(String, String, String)} or {@link #sender(String)}.
 */
public record TemplateFrom(String type, String domainId, String code, String name, String senderId) {

    /** A verified domain with a manual local part ({@code code}). */
    public static TemplateFrom domain(String domainId, String code) {
        return domain(domainId, code, null);
    }

    /** A verified domain with a manual local part ({@code code}) and display name. */
    public static TemplateFrom domain(String domainId, String code, String name) {
        return new TemplateFrom("domain", domainId, code, name, null);
    }

    /** A saved sender profile. */
    public static TemplateFrom sender(String senderId) {
        return new TemplateFrom("sender", null, null, null, senderId);
    }

    /** The request-body shape, with only the keys relevant to this sender variant. */
    public Map<String, Object> toBody() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type);
        if (senderId != null) map.put("senderId", senderId);
        if (domainId != null) map.put("domainId", domainId);
        if (code != null) map.put("code", code);
        if (name != null) map.put("name", name);
        return map;
    }
}
