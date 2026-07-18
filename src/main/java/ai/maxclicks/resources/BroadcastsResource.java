package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Broadcast;
import ai.maxclicks.models.BroadcastAudienceGenerateResponse;
import ai.maxclicks.models.BroadcastCreateParams;
import ai.maxclicks.models.BroadcastMetricsResponse;
import ai.maxclicks.models.BroadcastRun;
import ai.maxclicks.models.BroadcastUpdateParams;
import ai.maxclicks.models.Deleted;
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

    /** Creates a broadcast with an audience and optional inline raw email content. */
    public Broadcast create(BroadcastCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/broadcasts").body(params.toBody()).build(), Broadcast.class);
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

    /** Hard-deletes a broadcast and cascades its runs. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/broadcasts/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }

    /** Sends the broadcast now, gated by the app's readiness checks. Sending itself is asynchronous. */
    public Broadcast send(String id) {
        return http.request(
                RequestSpec.of("POST", "/broadcasts/" + Uris.encodePathSegment(id) + "/send").build(),
                Broadcast.class);
    }

    /** Schedules the broadcast to send at the given time, gated by the app's readiness checks. */
    public Broadcast send(String id, String scheduledFor) {
        return http.request(
                RequestSpec.of("POST", "/broadcasts/" + Uris.encodePathSegment(id) + "/send")
                        .body(Map.of("scheduledFor", scheduledFor))
                        .build(),
                Broadcast.class);
    }

    /**
     * Generates and persists a {@code custom filter} audience from a natural-language prompt (an AI
     * call). The generated expression is never returned, only its description and a live matching count.
     */
    public BroadcastAudienceGenerateResponse generateAudience(String id, String requirements) {
        return http.request(
                RequestSpec.of("POST", "/broadcasts/" + Uris.encodePathSegment(id) + "/audience/generate")
                        .body(Map.of("requirements", requirements))
                        .build(),
                BroadcastAudienceGenerateResponse.class);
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
