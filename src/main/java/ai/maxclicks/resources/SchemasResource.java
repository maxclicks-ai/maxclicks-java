package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.Schema;
import ai.maxclicks.models.SchemaCreateParams;
import ai.maxclicks.models.SchemaType;
import ai.maxclicks.models.SchemaUpdateParams;
import java.util.List;

/** Manage the space's schemas. */
public final class SchemasResource {

    private final RestClient http;

    public SchemasResource(RestClient http) {
        this.http = http;
    }

    /** Lists every schema in the space. Paginated. */
    public Page<Schema> list() {
        return list(null, null, null);
    }

    /**
     * Lists the space's schemas, optionally filtered by one or more types. Paginated.
     *
     * @param types  schema types to include, or {@code null} for all
     * @param limit  page size (1..200, default 50), or {@code null}
     * @param offset rows to skip (0..10000, default 0), or {@code null}
     */
    public Page<Schema> list(List<SchemaType> types, Integer limit, Integer offset) {
        List<String> wireTypes = types == null ? null : types.stream().map(SchemaType::wire).toList();
        PageFetcher<Schema> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/schemas")
                        .query("type", wireTypes)
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                Schema.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a single schema by id or slug. */
    public Schema get(String schema) {
        return http.request(
                RequestSpec.of("GET", "/schemas/" + Uris.encodePathSegment(schema)).build(), Schema.class);
    }

    /** Creates a contact, object, or event schema. */
    public Schema create(SchemaCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/schemas").body(params.toBody()).build(), Schema.class);
    }

    /** Partially updates a schema's name, plural name, and/or description. */
    public Schema update(String schema, SchemaUpdateParams params) {
        return http.request(
                RequestSpec.of("PATCH", "/schemas/" + Uris.encodePathSegment(schema)).body(params.toBody()).build(),
                Schema.class);
    }

    /** Hard-deletes a schema and cascades its records. */
    public Deleted delete(String schema) {
        return http.request(
                RequestSpec.of("DELETE", "/schemas/" + Uris.encodePathSegment(schema)).build(), Deleted.class);
    }
}
