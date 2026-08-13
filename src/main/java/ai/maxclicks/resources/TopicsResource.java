package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Topic;

/** Read access to the space's communication topics. */
public final class TopicsResource {

    private final RestClient http;

    public TopicsResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's communication topics. Paginated. */
    public Page<Topic> list() {
        return list(null, null);
    }

    /** Lists the space's communication topics with paging. */
    public Page<Topic> list(Integer limit, Integer offset) {
        PageFetcher<Topic> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/topics").query("limit", pageLimit).query("offset", pageOffset).build(),
                Topic.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a communication topic by id. */
    public Topic get(String id) {
        return http.request(
                RequestSpec.of("GET", "/topics/" + Uris.encodePathSegment(id)).build(), Topic.class);
    }
}
