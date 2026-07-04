package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Attribute;

/** Read access to a schema's attributes (base and custom). */
public final class AttributesResource {

    private final RestClient http;

    public AttributesResource(RestClient http) {
        this.http = http;
    }

    /** Lists a schema's attributes: base attributes first, then custom. Paginated. */
    public Page<Attribute> list(String schema) {
        return list(schema, null, null);
    }

    /** Lists a schema's attributes with paging. */
    public Page<Attribute> list(String schema, Integer limit, Integer offset) {
        String path = "/schemas/" + Uris.encodePathSegment(schema) + "/attributes";
        PageFetcher<Attribute> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", path).query("limit", pageLimit).query("offset", pageOffset).build(),
                Attribute.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches one attribute by {@code base:<key>}, a custom attribute id, or a raw key. */
    public Attribute get(String schema, String attribute) {
        String path = "/schemas/" + Uris.encodePathSegment(schema) + "/attributes/" + Uris.encodePathSegment(attribute);
        return http.request(RequestSpec.of("GET", path).build(), Attribute.class);
    }
}
