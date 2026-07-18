package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory for a broadcast's audience on create/update. A {@code custom filter} audience can only be
 * set via {@code broadcasts.generateAudience}, never directly here.
 */
public final class BroadcastAudienceInput {

    private BroadcastAudienceInput() {}

    /** Every contact in the broadcast's contact schema. */
    public static Map<String, Object> all() {
        Map<String, Object> audience = new LinkedHashMap<>();
        audience.put("type", "all");
        return audience;
    }

    /** Only contacts in the given segment. */
    public static Map<String, Object> segment(String segmentId) {
        Map<String, Object> audience = new LinkedHashMap<>();
        audience.put("type", "segment");
        audience.put("segmentId", segmentId);
        return audience;
    }
}
