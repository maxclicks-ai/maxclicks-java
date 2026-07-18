package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parameters for creating a template from raw editor content. Build with
 * {@link #builder(boolean, String, String, String, List, List)}. {@code bodyFormat}
 * is {@code mjml} or {@code html}.
 */
public final class TemplateCreateParams {

    private final Map<String, Object> body;

    private TemplateCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(
            boolean transactional,
            String bodyFormat,
            String subject,
            String body,
            List<String> recipientDataPath,
            List<DataRepresentationProperty> expectedDataRepresentation) {
        return new Builder(transactional, bodyFormat, subject, body, recipientDataPath, expectedDataRepresentation);
    }

    /** Fluent builder for {@link TemplateCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(
                boolean transactional,
                String bodyFormat,
                String subject,
                String body,
                List<String> recipientDataPath,
                List<DataRepresentationProperty> expectedDataRepresentation) {
            this.body.put("transactional", transactional);
            Map<String, Object> content = new LinkedHashMap<>();
            content.put("bodyFormat", bodyFormat);
            content.put("subject", subject);
            content.put("body", body);
            this.body.put("content", content);
            this.body.put("recipientDataPath", recipientDataPath);
            this.body.put(
                    "expectedDataRepresentation",
                    expectedDataRepresentation.stream().map(DataRepresentationProperty::toBody).toList());
        }

        public Builder name(String name) {
            body.put("name", name);
            return this;
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        /** The sender. Build with {@link TemplateFrom}. */
        public Builder from(TemplateFrom from) {
            body.put("from", from.toBody());
            return this;
        }

        public Builder communicationTopicId(String communicationTopicId) {
            body.put("communicationTopicId", communicationTopicId);
            return this;
        }

        /** Evaluated-attribute expansions to compute at send time. Build with {@link AttributeExpansions}. */
        public Builder attributeExpansions(Map<String, Object> attributeExpansions) {
            body.put("attributeExpansions", attributeExpansions);
            return this;
        }

        public TemplateCreateParams build() {
            return new TemplateCreateParams(body);
        }
    }
}
