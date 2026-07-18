package ai.maxclicks;

import ai.maxclicks.http.JdkTransport;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Transport;
import ai.maxclicks.models.Me;
import ai.maxclicks.resources.ApiKeysResource;
import ai.maxclicks.resources.AttributesResource;
import ai.maxclicks.resources.BroadcastsResource;
import ai.maxclicks.resources.DomainsResource;
import ai.maxclicks.resources.EmailsResource;
import ai.maxclicks.resources.EventsResource;
import ai.maxclicks.resources.FormsResource;
import ai.maxclicks.resources.ImportsResource;
import ai.maxclicks.resources.RecordsResource;
import ai.maxclicks.resources.SchemasResource;
import ai.maxclicks.resources.SegmentsResource;
import ai.maxclicks.resources.SendersResource;
import ai.maxclicks.resources.SuppressionsResource;
import ai.maxclicks.resources.TemplatesResource;
import ai.maxclicks.resources.TopicsResource;
import ai.maxclicks.resources.WebhooksResource;
import ai.maxclicks.resources.WorkflowsResource;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The maxclicks Public API v1 client.
 *
 * <pre>{@code
 * Maxclicks mc = Maxclicks.builder().apiKey("sk_live_...").build();
 * Me me = mc.me();
 * MaxclicksRecord contact = mc.records().upsert("students", Map.of("email", "a@b.com", "firstName", "Ada"));
 * for (MaxclicksRecord record : mc.records().list("students")) System.out.println(record.id());
 * }</pre>
 */
public final class Maxclicks {

    /** The default live base URL. */
    public static final String DEFAULT_BASE_URL = "https://api.maxclicks.ai/v1";
    /** The staging base URL. */
    public static final String STAGE_BASE_URL = "https://api-stage.maxclicks.ai/v1";
    /** The default per-request timeout. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(60);
    /** The default number of additional retry attempts. */
    public static final int DEFAULT_MAX_RETRIES = 2;

    private final RestClient http;

    private final SchemasResource schemas;
    private final AttributesResource attributes;
    private final RecordsResource records;
    private final ImportsResource imports;
    private final SuppressionsResource suppressions;
    private final EventsResource events;
    private final DomainsResource domains;
    private final SendersResource senders;
    private final TopicsResource topics;
    private final SegmentsResource segments;
    private final BroadcastsResource broadcasts;
    private final TemplatesResource templates;
    private final WebhooksResource webhooks;
    private final WorkflowsResource workflows;
    private final ApiKeysResource apiKeys;
    private final FormsResource forms;
    private final EmailsResource emails;

    private Maxclicks(RestClient http) {
        this.http = http;
        this.schemas = new SchemasResource(http);
        this.attributes = new AttributesResource(http);
        this.records = new RecordsResource(http);
        this.imports = new ImportsResource(http);
        this.suppressions = new SuppressionsResource(http);
        this.events = new EventsResource(http);
        this.domains = new DomainsResource(http);
        this.senders = new SendersResource(http);
        this.topics = new TopicsResource(http);
        this.segments = new SegmentsResource(http);
        this.broadcasts = new BroadcastsResource(http);
        this.templates = new TemplatesResource(http);
        this.webhooks = new WebhooksResource(http);
        this.workflows = new WorkflowsResource(http);
        this.apiKeys = new ApiKeysResource(http);
        this.forms = new FormsResource(http);
        this.emails = new EmailsResource(http);
    }

    /** Builds a client from a resolved config (advanced / testing). */
    public static Maxclicks fromConfig(MaxclicksConfig config) {
        return new Maxclicks(new RestClient(config));
    }

    /** Builds a client around a pre-wired {@link RestClient} (testing). */
    public static Maxclicks fromRestClient(RestClient http) {
        return new Maxclicks(http);
    }

    /** Starts building a client. */
    public static Builder builder() {
        return new Builder();
    }

    /** Identifies the calling API key: the key, its owner, the bound space, and the caller's role. */
    public Me me() {
        return http.request(RequestSpec.of("GET", "/me").build(), Me.class);
    }

    /** Read access to the space's schemas. */
    public SchemasResource schemas() {
        return schemas;
    }

    /** Read access to a schema's attributes. */
    public AttributesResource attributes() {
        return attributes;
    }

    /** Contact and object record CRUD. */
    public RecordsResource records() {
        return records;
    }

    /** Import contact or object records from uploaded CSV files. */
    public ImportsResource imports() {
        return imports;
    }

    /** Email suppression list management (admin key). */
    public SuppressionsResource suppressions() {
        return suppressions;
    }

    /** Fire and read trigger events. */
    public EventsResource events() {
        return events;
    }

    /** Manage sending domains and their DNS verification. */
    public DomainsResource domains() {
        return domains;
    }

    /** Saved sender profiles (local part, display name, and verified domain). */
    public SendersResource senders() {
        return senders;
    }

    /** Manage the space's communication topics. */
    public TopicsResource topics() {
        return topics;
    }

    /** Segments: named AI-generated contact filters over a contact schema. */
    public SegmentsResource segments() {
        return segments;
    }

    /** Manage broadcasts: mass sends to a contact schema's audience. */
    public BroadcastsResource broadcasts() {
        return broadcasts;
    }

    /** Manage and send stored templates. */
    public TemplatesResource templates() {
        return templates;
    }

    /** Manage outgoing webhooks. */
    public WebhooksResource webhooks() {
        return webhooks;
    }

    /** Trigger workflows and inspect their runs. */
    public WorkflowsResource workflows() {
        return workflows;
    }

    /** Self-service API key management (admin key). */
    public ApiKeysResource apiKeys() {
        return apiKeys;
    }

    /** Public form submission and double opt-in confirmation. */
    public FormsResource forms() {
        return forms;
    }

    /** Email recipient actions (one-click unsubscribe). */
    public EmailsResource emails() {
        return emails;
    }

    /** Builder for a {@link Maxclicks} client. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl = DEFAULT_BASE_URL;
        private Duration timeout = DEFAULT_TIMEOUT;
        private int maxRetries = DEFAULT_MAX_RETRIES;
        private Transport transport;
        private final Map<String, String> defaultHeaders = new LinkedHashMap<>();
        private OnWarning onWarning;

        private Builder() {}

        /** Bearer API key. Falls back to the {@code MAXCLICKS_API_KEY} environment variable. */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /** API base URL. Defaults to the live public API. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** Per-request timeout. Defaults to 60 seconds. */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /** Number of additional retry attempts on retryable failures. Defaults to 2. */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /** A custom transport (for testing or non-standard runtimes). */
        public Builder transport(Transport transport) {
            this.transport = transport;
            return this;
        }

        /** Adds an extra header merged into every request. */
        public Builder defaultHeader(String name, String value) {
            this.defaultHeaders.put(name, value);
            return this;
        }

        /** Invoked with any warnings the API returns for a call. */
        public Builder onWarning(OnWarning onWarning) {
            this.onWarning = onWarning;
            return this;
        }

        /** Resolves the config (reading the environment for a missing key) and builds the client. */
        public Maxclicks build() {
            String resolvedKey = apiKey != null ? apiKey : System.getenv("MAXCLICKS_API_KEY");
            String normalizedBaseUrl = baseUrl == null ? DEFAULT_BASE_URL : baseUrl.replaceAll("/+$", "");
            Transport resolvedTransport = transport != null ? transport : new JdkTransport();
            MaxclicksConfig config = new MaxclicksConfig(
                    resolvedKey,
                    normalizedBaseUrl,
                    timeout == null ? DEFAULT_TIMEOUT : timeout,
                    Math.max(0, maxRetries),
                    resolvedTransport,
                    Map.copyOf(defaultHeaders),
                    onWarning);
            return new Maxclicks(new RestClient(config));
        }
    }
}
