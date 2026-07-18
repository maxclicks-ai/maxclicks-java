package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Inline raw email content for a broadcast, with no rich-editor structure. Build with
 * {@link #builder(String, String, String)}, passing {@code bodyFormat} as {@code mjml} or {@code html}.
 */
public final class BroadcastContentInput {

    private final Map<String, Object> body;

    private BroadcastContentInput(Map<String, Object> body) {
        this.body = body;
    }

    /** The content object as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    /**
     * @param bodyFormat {@code mjml} or {@code html}
     * @param subject    the email subject
     * @param body       the raw {@code mjml} or {@code html} body
     */
    public static Builder builder(String bodyFormat, String subject, String body) {
        return new Builder(bodyFormat, subject, body);
    }

    /** Fluent builder for {@link BroadcastContentInput}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String bodyFormat, String subject, String bodyContent) {
            body.put("bodyFormat", bodyFormat);
            body.put("subject", subject);
            body.put("body", bodyContent);
        }

        /** Whether this content is transactional. Defaults to {@code false} server-side. */
        public Builder transactional(boolean transactional) {
            body.put("transactional", transactional);
            return this;
        }

        /** The sender. Build with {@link TemplateFrom}. */
        public Builder from(TemplateFrom from) {
            body.put("from", from.toBody());
            return this;
        }

        /** The communication topic to send under, or {@code null} for none. */
        public Builder communicationTopicId(String communicationTopicId) {
            body.put("communicationTopicId", communicationTopicId);
            return this;
        }

        public BroadcastContentInput build() {
            return new BroadcastContentInput(body);
        }
    }
}
