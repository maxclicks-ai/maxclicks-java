package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parameters for creating an import from an already-uploaded CSV. Build with
 * {@link #builder(String, long)}.
 */
public final class ImportCreateParams {

    private final Map<String, Object> body;

    private ImportCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(String fileUrl, long byteSize) {
        return new Builder(fileUrl, byteSize);
    }

    /** Fluent builder for {@link ImportCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String fileUrl, long byteSize) {
            body.put("fileUrl", fileUrl);
            body.put("byteSize", byteSize);
        }

        /** Original file name to record on the import. */
        public Builder fileName(String fileName) {
            body.put("fileName", fileName);
            return this;
        }

        /** Tags applied to every imported record. */
        public Builder defaultTags(List<String> tags) {
            body.put("defaultTags", tags);
            return this;
        }

        /** Communication channels every imported contact is subscribed to. */
        public Builder defaultSubscriptions(List<CommunicationChannel> subscriptions) {
            body.put("defaultSubscriptions", subscriptions.stream().map(CommunicationChannel::wire).toList());
            return this;
        }

        public ImportCreateParams build() {
            return new ImportCreateParams(body);
        }
    }
}
