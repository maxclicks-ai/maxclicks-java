package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parameters for updating a template. Only the set fields are sent; at least one is required. */
public final class TemplateUpdateParams {

    private final Map<String, Object> body;

    private TemplateUpdateParams(Map<String, Object> body) {
        this.body = body;
    }

    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link TemplateUpdateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder() {}

        public Builder name(String name) {
            body.put("name", name);
            return this;
        }

        public Builder description(String description) {
            body.put("description", description);
            return this;
        }

        public Builder transactional(boolean transactional) {
            body.put("transactional", transactional);
            return this;
        }

        /** Replaces the raw editor content. {@code bodyFormat} is {@code mjml} or {@code html}. */
        public Builder content(String bodyFormat, String subject, String body) {
            Map<String, Object> content = new LinkedHashMap<>();
            content.put("bodyFormat", bodyFormat);
            content.put("subject", subject);
            content.put("body", body);
            this.body.put("content", content);
            return this;
        }

        /** The sender. Build with {@link TemplateFrom}. */
        public Builder from(TemplateFrom from) {
            body.put("from", from.toBody());
            return this;
        }

        /** The recipient path into the data payload. Build with {@link DataPath}. */
        public Builder recipientDataPath(List<String> recipientDataPath) {
            body.put("recipientDataPath", recipientDataPath);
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

        /** The expected data representation. Build entries with {@link DataRepresentationProperty}. */
        public Builder expectedDataRepresentation(List<DataRepresentationProperty> expectedDataRepresentation) {
            body.put(
                    "expectedDataRepresentation",
                    expectedDataRepresentation.stream().map(DataRepresentationProperty::toBody).toList());
            return this;
        }

        public TemplateUpdateParams build() {
            return new TemplateUpdateParams(body);
        }
    }
}
