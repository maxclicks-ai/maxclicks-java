package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parameters for creating a webhook. Build with {@link #builder(String, WebhookTrigger)}. */
public final class WebhookCreateParams {

    private final Map<String, Object> body;

    private WebhookCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(String url, WebhookTrigger trigger) {
        return new Builder(url, trigger);
    }

    /** Fluent builder for {@link WebhookCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String url, WebhookTrigger trigger) {
            body.put("url", url);
            body.put("trigger", trigger.wire());
        }

        /** Required and non-empty only when the trigger is {@code email event}. */
        public Builder emailEventTypes(List<EmailEventType> types) {
            body.put("emailEventTypes", types.stream().map(EmailEventType::wire).toList());
            return this;
        }

        /** Schema id or slug. Required for every trigger except {@code email event}. */
        public Builder schemaId(String schemaId) {
            body.put("schemaId", schemaId);
            return this;
        }

        /** Defaults server-side to {@code {type: none}}. Use {@link WebhookCondition}. */
        public Builder condition(Map<String, Object> condition) {
            body.put("condition", condition);
            return this;
        }

        public WebhookCreateParams build() {
            return new WebhookCreateParams(body);
        }
    }
}
