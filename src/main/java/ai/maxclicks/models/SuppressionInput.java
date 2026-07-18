package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Input for suppressing an email identifier. */
public final class SuppressionInput {

    private final Map<String, Object> body;

    private SuppressionInput(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static SuppressionInput of(String identifier, SuppressionCreateReason reason) {
        return of(identifier, reason, null);
    }

    public static SuppressionInput of(String identifier, SuppressionCreateReason reason, String notes) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("identifier", identifier);
        body.put("reason", reason.wire());
        if (notes != null) body.put("notes", notes);
        return new SuppressionInput(body);
    }
}
