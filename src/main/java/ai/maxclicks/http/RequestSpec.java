package ai.maxclicks.http;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An internal description of one API call. Path segments must already be encoded
 * by the caller; query values may be scalars or {@link List} (repeated params).
 */
public final class RequestSpec {

    private final String method;
    private final String path;
    private final Map<String, Object> query;
    private final Object body;
    private final Map<String, String> formBody;
    private final boolean auth;
    private final Set<Integer> acceptStatuses;

    private RequestSpec(Builder builder) {
        this.method = builder.method;
        this.path = builder.path;
        this.query = builder.query;
        this.body = builder.body;
        this.formBody = builder.formBody;
        this.auth = builder.auth;
        this.acceptStatuses = builder.acceptStatuses;
    }

    public String method() {
        return method;
    }

    public String path() {
        return path;
    }

    public Map<String, Object> query() {
        return query;
    }

    public Object body() {
        return body;
    }

    public Map<String, String> formBody() {
        return formBody;
    }

    public boolean auth() {
        return auth;
    }

    public Set<Integer> acceptStatuses() {
        return acceptStatuses;
    }

    public static Builder of(String method, String path) {
        return new Builder(method, path);
    }

    /** Fluent builder for a {@link RequestSpec}. */
    public static final class Builder {
        private final String method;
        private final String path;
        private final Map<String, Object> query = new LinkedHashMap<>();
        private Object body;
        private Map<String, String> formBody;
        private boolean auth = true;
        private Set<Integer> acceptStatuses = Set.of();

        private Builder(String method, String path) {
            this.method = method;
            this.path = path;
        }

        /** Adds a query parameter; {@code null} values are ignored. */
        public Builder query(String key, Object value) {
            if (value != null) query.put(key, value);
            return this;
        }

        public Builder body(Object body) {
            this.body = body;
            return this;
        }

        public Builder formBody(Map<String, String> formBody) {
            this.formBody = formBody;
            return this;
        }

        public Builder auth(boolean auth) {
            this.auth = auth;
            return this;
        }

        public Builder acceptStatuses(Integer... statuses) {
            this.acceptStatuses = Set.of(statuses);
            return this;
        }

        public RequestSpec build() {
            return new RequestSpec(this);
        }
    }
}
