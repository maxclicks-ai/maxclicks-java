package ai.maxclicks.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for adding a domain. Build with {@link #builder(String)}. */
public final class DomainCreateParams {

    private final Map<String, Object> body;

    private DomainCreateParams(Map<String, Object> body) {
        this.body = body;
    }

    /** The request body as a map. */
    public Map<String, Object> toBody() {
        return body;
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    /** Fluent builder for {@link DomainCreateParams}. */
    public static final class Builder {
        private final Map<String, Object> body = new LinkedHashMap<>();

        private Builder(String name) {
            body.put("name", name);
        }

        /** The bounce-handling subdomain label. Defaults server-side to {@code send}. */
        public Builder customReturnPath(String customReturnPath) {
            body.put("customReturnPath", customReturnPath);
            return this;
        }

        public DomainCreateParams build() {
            return new DomainCreateParams(body);
        }
    }
}
