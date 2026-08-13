package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.AuditTrailEntry;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.MaxclicksRecord;
import java.util.Map;

/** Create, read, update, and delete contact and object records within a schema. */
public final class RecordsResource {

    private final RestClient http;

    public RecordsResource(RestClient http) {
        this.http = http;
    }

    private String base(String schema) {
        return "/schemas/" + Uris.encodePathSegment(schema) + "/records";
    }

    /** Strictly creates a record (never updates an existing one). Any input {@code id} is ignored. */
    public MaxclicksRecord create(String schema, Map<String, ?> input) {
        return create(schema, input, null);
    }

    /**
     * Strictly creates a record, sending {@code idempotencyKey} as the
     * {@code Idempotency-Key} header so a retry replays the first result instead of
     * creating a second record.
     *
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public MaxclicksRecord create(String schema, Map<String, ?> input, String idempotencyKey) {
        return http.request(
                RequestSpec.of("POST", base(schema))
                        .body(input)
                        .idempotencyKey(idempotencyKey)
                        .build(),
                MaxclicksRecord.class);
    }

    /** Creates or updates a record by identity (contact: id/userId/email/phone; object: id/externalId). */
    public MaxclicksRecord upsert(String schema, Map<String, ?> input) {
        return upsert(schema, input, null);
    }

    /**
     * Creates or updates a record by identity, sending {@code idempotencyKey} as the
     * {@code Idempotency-Key} header.
     *
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public MaxclicksRecord upsert(String schema, Map<String, ?> input, String idempotencyKey) {
        return http.request(
                RequestSpec.of("POST", base(schema) + "/upsert")
                        .body(input)
                        .idempotencyKey(idempotencyKey)
                        .build(),
                MaxclicksRecord.class);
    }

    /** Lists records in a schema, oldest first. Paginated. */
    public Page<MaxclicksRecord> list(String schema) {
        return list(schema, null, null);
    }

    /** Lists records in a schema with paging. */
    public Page<MaxclicksRecord> list(String schema, Integer limit, Integer offset) {
        PageFetcher<MaxclicksRecord> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", base(schema))
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                MaxclicksRecord.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches one record by its platform id. */
    public MaxclicksRecord get(String schema, String id) {
        return http.request(
                RequestSpec.of("GET", base(schema) + "/" + Uris.encodePathSegment(id)).build(), MaxclicksRecord.class);
    }

    /** Partially updates a record. An explicit {@code null} value clears a nullable field. */
    public MaxclicksRecord update(String schema, String id, Map<String, ?> input) {
        return http.request(
                RequestSpec.of("PATCH", base(schema) + "/" + Uris.encodePathSegment(id)).body(input).build(),
                MaxclicksRecord.class);
    }

    /** Deletes a record by its platform id. */
    public Deleted delete(String schema, String id) {
        return http.request(
                RequestSpec.of("DELETE", base(schema) + "/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }

    /** Lists a contact's consent audit trail, newest first. Paginated. */
    public Page<AuditTrailEntry> auditTrail(String schema, String id) {
        return auditTrail(schema, id, null, null, null);
    }

    /** Lists a contact's consent audit trail with an optional channel filter and paging. */
    public Page<AuditTrailEntry> auditTrail(String schema, String id, String channel, Integer limit, Integer offset) {
        String path = base(schema) + "/" + Uris.encodePathSegment(id) + "/audit-trail";
        PageFetcher<AuditTrailEntry> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", path)
                        .query("channel", channel)
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                AuditTrailEntry.class);
        return Page.first(fetcher, limit, offset);
    }
}
