package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Factory for the webhook filter {@code condition} object. */
public final class WebhookCondition {

    private WebhookCondition() {}

    /** No filtering: every matching trigger delivers. */
    public static Map<String, Object> none() {
        Map<String, Object> condition = new LinkedHashMap<>();
        condition.put("type", "none");
        return condition;
    }

    /** Deliver only for contacts in the given segment (contact triggers only). */
    public static Map<String, Object> segment(String segmentId) {
        Map<String, Object> condition = new LinkedHashMap<>();
        condition.put("type", "segment");
        condition.put("segmentId", segmentId);
        return condition;
    }

    /**
     * Deliver only when an AI-generated filter matches. The {@code requirements} are a
     * natural-language description of the criteria; generating the filter is billed.
     */
    public static Map<String, Object> customFilter(String requirements) {
        Map<String, Object> condition = new LinkedHashMap<>();
        condition.put("type", "custom filter");
        condition.put("requirements", requirements);
        return condition;
    }
}
