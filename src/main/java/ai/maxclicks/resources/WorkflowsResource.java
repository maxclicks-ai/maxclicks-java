package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Workflow;
import ai.maxclicks.models.WorkflowRun;
import java.util.Map;

/** Read workflows, inspect their runs, control pausing, and trigger incoming-webhook steps. */
public final class WorkflowsResource {

    private final RestClient http;

    public WorkflowsResource(RestClient http) {
        this.http = http;
    }

    /** Lists every workflow in the space. Paginated. */
    public Page<Workflow> list() {
        return list(null, null);
    }

    /**
     * Lists the space's workflows. Paginated.
     *
     * @param limit  page size (1..200, default 50), or {@code null}
     * @param offset rows to skip (0..10000, default 0), or {@code null}
     */
    public Page<Workflow> list(Integer limit, Integer offset) {
        PageFetcher<Workflow> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/workflows")
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                Workflow.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a single workflow by id. */
    public Workflow get(String id) {
        return http.request(
                RequestSpec.of("GET", "/workflows/" + Uris.encodePathSegment(id)).build(), Workflow.class);
    }

    /** Pauses a workflow, stopping new runs while in-flight runs finish normally. */
    public Workflow pause(String id) {
        return http.request(
                RequestSpec.of("POST", "/workflows/" + Uris.encodePathSegment(id) + "/pause").build(),
                Workflow.class);
    }

    /** Unpauses a workflow so new runs can start again. */
    public Workflow unpause(String id) {
        return http.request(
                RequestSpec.of("POST", "/workflows/" + Uris.encodePathSegment(id) + "/unpause").build(),
                Workflow.class);
    }

    /** Lists a workflow's runs. Paginated. */
    public Page<WorkflowRun> runs(String id) {
        return runs(id, null, null);
    }

    /**
     * Lists a workflow's runs. Paginated.
     *
     * @param id     the workflow id
     * @param limit  page size (1..200, default 50), or {@code null}
     * @param offset rows to skip (0..10000, default 0), or {@code null}
     */
    public Page<WorkflowRun> runs(String id, Integer limit, Integer offset) {
        String path = "/workflows/" + Uris.encodePathSegment(id) + "/runs";
        PageFetcher<WorkflowRun> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", path)
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                WorkflowRun.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a single run of a workflow by run id. */
    public WorkflowRun getRun(String id, String runId) {
        return http.request(
                RequestSpec.of(
                                "GET",
                                "/workflows/"
                                        + Uris.encodePathSegment(id)
                                        + "/runs/"
                                        + Uris.encodePathSegment(runId))
                        .build(),
                WorkflowRun.class);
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
        trigger(reference, body, null);
    }

    /**
     * Starts a workflow run from an incoming-webhook step, sending
     * {@code idempotencyKey} as the {@code Idempotency-Key} header. This is the
     * recommended way to make a retried external webhook delivery safe.
     *
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public void trigger(String reference, Object body, String idempotencyKey) {
        http.requestVoid(RequestSpec.of("POST", "/workflows/" + Uris.encodePathSegment(reference))
                .body(body == null ? Map.of() : body)
                .idempotencyKey(idempotencyKey)
                .build());
    }
}
