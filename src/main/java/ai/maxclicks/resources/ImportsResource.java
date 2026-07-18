package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Import;
import ai.maxclicks.models.ImportCreateParams;

/** Import contact or object records from uploaded CSV files. */
public final class ImportsResource {

    private final RestClient http;

    public ImportsResource(RestClient http) {
        this.http = http;
    }

    /** Lists a schema's imports, newest first. Paginated. */
    public Page<Import> list(String schema) {
        return list(schema, null, null);
    }

    /** Lists a schema's imports with paging. */
    public Page<Import> list(String schema, Integer limit, Integer offset) {
        String path = "/schemas/" + Uris.encodePathSegment(schema) + "/imports";
        PageFetcher<Import> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", path).query("limit", pageLimit).query("offset", pageOffset).build(),
                Import.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Starts an import into a contact or object schema from an already-uploaded CSV. */
    public Import create(String schema, ImportCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/schemas/" + Uris.encodePathSegment(schema) + "/imports")
                        .body(params.toBody())
                        .build(),
                Import.class);
    }

    /** Fetches an import by id. */
    public Import get(String id) {
        return http.request(
                RequestSpec.of("GET", "/imports/" + Uris.encodePathSegment(id)).build(), Import.class);
    }

    /** Downloads the failure-row CSV as raw text. */
    public String downloadFailureLog(String id) {
        return http.requestText(
                RequestSpec.of("GET", "/imports/" + Uris.encodePathSegment(id) + "/failure-log").build());
    }

    /** Cancels a pending or running import. */
    public Import cancel(String id) {
        return http.request(
                RequestSpec.of("POST", "/imports/" + Uris.encodePathSegment(id) + "/cancel").build(), Import.class);
    }
}
