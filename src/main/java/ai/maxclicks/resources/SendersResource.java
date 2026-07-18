package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.Sender;
import ai.maxclicks.models.SenderCreateParams;
import ai.maxclicks.models.SenderUpdateParams;

/** Manage saved sender profiles. */
public final class SendersResource {

    private final RestClient http;

    public SendersResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's senders. Paginated. */
    public Page<Sender> list() {
        return list(null, null);
    }

    /** Lists the space's senders with paging. */
    public Page<Sender> list(Integer limit, Integer offset) {
        PageFetcher<Sender> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/senders").query("limit", pageLimit).query("offset", pageOffset).build(),
                Sender.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Creates a saved sender profile. The domain must belong to the space but need not be verified yet. */
    public Sender create(SenderCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/senders").body(params.toBody()).build(), Sender.class);
    }

    /** Fetches a sender by id. */
    public Sender get(String id) {
        return http.request(
                RequestSpec.of("GET", "/senders/" + Uris.encodePathSegment(id)).build(), Sender.class);
    }

    /** Updates a sender's name, description, code, and/or domain. */
    public Sender update(String id, SenderUpdateParams params) {
        return http.request(
                RequestSpec.of("PATCH", "/senders/" + Uris.encodePathSegment(id)).body(params.toBody()).build(),
                Sender.class);
    }

    /** Permanently deletes a sender. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/senders/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }
}
