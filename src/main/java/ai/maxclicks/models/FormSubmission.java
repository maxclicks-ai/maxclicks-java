package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** A public form submission body: the contact plus optional consent and captcha. */
public final class FormSubmission {

    private final Map<String, Object> body;

    private FormSubmission(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(Map<String, ?> contact) {
        return new Builder(contact);
    }

    /** Fluent builder for a {@link FormSubmission}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(Map<String, ?> contact) {
            body.put("contact", contact);
        }

        public Builder emailMarketingConsent(boolean consent) {
            body.put("emailMarketingConsent", consent);
            return this;
        }

        public Builder captchaToken(String token) {
            body.put("captchaToken", token);
            return this;
        }

        public FormSubmission build() {
            return new FormSubmission(body);
        }
    }
}
