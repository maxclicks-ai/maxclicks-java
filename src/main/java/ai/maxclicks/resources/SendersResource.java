package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.models.Sender;

/** Read access to the space's saved sender profiles. */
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
}
