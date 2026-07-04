package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parameters for updating a webhook. Only the set fields are sent. */
public final class WebhookUpdateParams {

    private final Map<String, Object> body;

    private WebhookUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link WebhookUpdateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder() {}

        public Builder url(String url) {
            body.put("url", url);
            return this;
        }

        /** Only allowed when the webhook's trigger is {@code email event}. */
        public Builder emailEventTypes(List<EmailEventType> types) {
            body.put("emailEventTypes", types.stream().map(EmailEventType::wire).toList());
            return this;
        }

        public Builder condition(Map<String, Object> condition) {
            body.put("condition", condition);
            return this;
        }

        /** {@code circuit breaker} is not settable via the API. */
        public Builder status(WebhookStatus status) {
            body.put("status", status.wire());
            return this;
        }

        public WebhookUpdateParams build() {
            return new WebhookUpdateParams(body);
        }
    }
}
