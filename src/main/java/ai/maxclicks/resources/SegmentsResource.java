package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.MaxclicksRecord;
import ai.maxclicks.models.Segment;
import ai.maxclicks.models.SegmentCount;
import ai.maxclicks.models.SegmentCreateParams;
import ai.maxclicks.models.SegmentUpdateParams;

/** Manage segments, named AI-generated contact filters over a contact schema. */
public final class SegmentsResource {

    private final RestClient http;

    public SegmentsResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's segments. Paginated. */
    public Page<Segment> list() {
        return list(null, null);
    }

    /** Lists the space's segments with paging. */
    public Page<Segment> list(Integer limit, Integer offset) {
        PageFetcher<Segment> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/segments").query("limit", pageLimit).query("offset", pageOffset).build(),
                Segment.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Generates a segment from a natural-language requirements prompt (an AI call) and persists it. */
    public Segment create(SegmentCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/segments").body(params.toBody()).build(), Segment.class);
    }

    /** Fetches a segment by id. */
    public Segment get(String id) {
        return http.request(
                RequestSpec.of("GET", "/segments/" + Uris.encodePathSegment(id)).build(), Segment.class);
    }

    /** Updates a segment's name and/or description; supplying requirements regenerates the condition. */
    public Segment update(String id, SegmentUpdateParams params) {
        return http.request(
                RequestSpec.of("PATCH", "/segments/" + Uris.encodePathSegment(id)).body(params.toBody()).build(),
                Segment.class);
    }

    /** Permanently deletes a segment. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/segments/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }

    /** Returns the live count of contacts matching the segment and the schema's total contact count. */
    public SegmentCount count(String id) {
        return http.request(
                RequestSpec.of("GET", "/segments/" + Uris.encodePathSegment(id) + "/count").build(),
                SegmentCount.class);
    }

    /** Lists the contacts currently matching the segment. Paginated. */
    public Page<MaxclicksRecord> contacts(String id) {
        return contacts(id, null, null);
    }

    /** Lists the contacts currently matching the segment with paging. */
    public Page<MaxclicksRecord> contacts(String id, Integer limit, Integer offset) {
        String path = "/segments/" + Uris.encodePathSegment(id) + "/contacts";
        PageFetcher<MaxclicksRecord> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", path)
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                MaxclicksRecord.class);
        return Page.first(fetcher, limit, offset);
    }
}
