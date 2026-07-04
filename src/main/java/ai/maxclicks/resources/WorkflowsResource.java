package ai.maxclicks.resources;

import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import java.util.Map;

/** Trigger workflows through their incoming-webhook steps. */
public final class WorkflowsResource {

    private final RestClient http;

    public WorkflowsResource(RestClient http) {
        this.http = http;
    }

    /** Starts a workflow run from an incoming-webhook step with an empty body. */
    public void trigger(String reference) {
        trigger(reference, Map.of());
    }

    /**
     * Starts a workflow run from an incoming-webhook step. {@code body} is validated
     * server-side against the step's configured JSON schema. The response body is
     * empty; on error this endpoint may return {@code text/plain}, which the SDK maps
     * onto the standard error type using the status line and the plain-text message.
     */
    public void trigger(String reference, Object body) {
        http.requestVoid(RequestSpec.of("POST", "/workflows/" + Uris.encodePathSegment(reference))
                .body(body == null ? Map.of() : body)
                .build());
    }
}
