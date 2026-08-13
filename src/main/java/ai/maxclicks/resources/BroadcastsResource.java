package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Broadcast;
import ai.maxclicks.models.BroadcastMetricsResponse;
import ai.maxclicks.models.BroadcastRun;
import ai.maxclicks.models.BroadcastUpdateParams;
import java.util.Map;

/** Manage broadcasts: one-shot mass sends to a contact schema's audience. */
public final class BroadcastsResource {

    private final RestClient http;

    public BroadcastsResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's broadcasts. Paginated. */
    public Page<Broadcast> list() {
        return list(null, null);
    }

    /** Lists the space's broadcasts with paging. */
    public Page<Broadcast> list(Integer limit, Integer offset) {
        PageFetcher<Broadcast> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/broadcasts").query("limit", pageLimit).query("offset", pageOffset).build(),
                Broadcast.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a broadcast by id. */
    public Broadcast get(String id) {
        return http.request(
                RequestSpec.of("GET", "/broadcasts/" + Uris.encodePathSegment(id)).build(), Broadcast.class);
    }

    /** Updates a broadcast's name, description, audience, and/or scheduled time. Rejected once sending has started. */
    public Broadcast update(String id, BroadcastUpdateParams params) {
        return http.request(
                RequestSpec.of("PATCH", "/broadcasts/" + Uris.encodePathSegment(id)).body(params.toBody()).build(),
                Broadcast.class);
    }

    /** Sends the broadcast now, gated by the app's readiness checks. Sending itself is asynchronous. */
    public Broadcast send(String id) {
        return send(id, null, null);
    }

    /** Schedules the broadcast to send at the given time, gated by the app's readiness checks. */
    public Broadcast send(String id, String scheduledFor) {
        return send(id, scheduledFor, null);
    }

    /**
     * Sends or schedules the broadcast, sending {@code idempotencyKey} as the
     * {@code Idempotency-Key} header so a retry cannot start a second mass send.
     *
     * @param scheduledFor   an ISO-8601 timestamp to schedule for, or {@code null} to send now
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public Broadcast send(String id, String scheduledFor, String idempotencyKey) {
        return http.request(
                RequestSpec.of("POST", "/broadcasts/" + Uris.encodePathSegment(id) + "/send")
                        .body(scheduledFor == null ? null : Map.of("scheduledFor", scheduledFor))
                        .idempotencyKey(idempotencyKey)
                        .build(),
                Broadcast.class);
    }

    /** Lists a broadcast's runs, one reduced record per recipient contact. Paginated. */
    public Page<BroadcastRun> runs(String id) {
        return runs(id, null, null);
    }

    /** Lists a broadcast's runs with paging. */
    public Page<BroadcastRun> runs(String id, Integer limit, Integer offset) {
        String path = "/broadcasts/" + Uris.encodePathSegment(id) + "/runs";
        PageFetcher<BroadcastRun> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", path).query("limit", pageLimit).query("offset", pageOffset).build(),
                BroadcastRun.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a broadcast's aggregated send, open, click, and bounce metrics. */
    public BroadcastMetricsResponse metrics(String id) {
        return http.request(
                RequestSpec.of("GET", "/broadcasts/" + Uris.encodePathSegment(id) + "/metrics").build(),
                BroadcastMetricsResponse.class);
    }
}
