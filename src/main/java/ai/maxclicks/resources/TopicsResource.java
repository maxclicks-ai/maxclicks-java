package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.Topic;
import ai.maxclicks.models.TopicCreateParams;
import ai.maxclicks.models.TopicUpdateParams;

/** Manage the space's communication topics. */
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

    /** Creates a communication topic. */
    public Topic create(TopicCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/topics").body(params.toBody()).build(), Topic.class);
    }

    /** Fetches a communication topic by id. */
    public Topic get(String id) {
        return http.request(
                RequestSpec.of("GET", "/topics/" + Uris.encodePathSegment(id)).build(), Topic.class);
    }

    /** Partially updates a topic's name, description, color, and/or private flag. */
    public Topic update(String id, TopicUpdateParams params) {
        return http.request(
                RequestSpec.of("PATCH", "/topics/" + Uris.encodePathSegment(id)).body(params.toBody()).build(),
                Topic.class);
    }

    /** Permanently deletes a topic. Fails with a conflict if it is referenced by a form or email template. */
    public Deleted delete(String id) {
        return delete(id, null);
    }

    /** Permanently deletes a topic. Pass {@code force = true} to bypass the in-use check. */
    public Deleted delete(String id, Boolean force) {
        return http.request(
                RequestSpec.of("DELETE", "/topics/" + Uris.encodePathSegment(id))
                        .query("force", force)
                        .build(),
                Deleted.class);
    }
}
