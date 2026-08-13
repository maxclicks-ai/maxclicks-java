package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.Suppression;
import ai.maxclicks.models.SuppressionBatchCreateResult;
import ai.maxclicks.models.SuppressionBatchDeleteResult;
import ai.maxclicks.models.SuppressionInput;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Manage the space's email suppression (do-not-contact) list. Requires an admin key. */
public final class SuppressionsResource {

    private final RestClient http;

    public SuppressionsResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's suppressions, newest first, including global suppressions. Paginated. */
    public Page<Suppression> list() {
        return list(null, null, null);
    }

    /**
     * Lists the space's suppressions with paging, optionally filtered to one email identifier.
     *
     * @param identifier email address to filter to, or {@code null} for all
     * @param limit      page size (1..200, default 50), or {@code null}
     * @param offset     rows to skip (0..10000, default 0), or {@code null}
     */
    public Page<Suppression> list(String identifier, Integer limit, Integer offset) {
        PageFetcher<Suppression> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/contacts/suppressions")
                        .query("identifier", identifier)
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                Suppression.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Suppresses an email identifier for the space. */
    public Suppression create(SuppressionInput input) {
        return http.request(
                RequestSpec.of("POST", "/contacts/suppressions").body(input.toBody()).build(), Suppression.class);
    }

    /** Bulk-creates 1 to 100 suppressions in one call. Each item is validated and processed independently. */
    public SuppressionBatchCreateResult batchCreate(List<SuppressionInput> inputs) {
        return batchCreate(inputs, null);
    }

    /**
     * Bulk-creates 1 to 100 suppressions, sending {@code idempotencyKey} as the
     * {@code Idempotency-Key} header.
     *
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public SuppressionBatchCreateResult batchCreate(List<SuppressionInput> inputs, String idempotencyKey) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("suppressions", inputs.stream().map(SuppressionInput::toBody).toList());
        return http.request(
                RequestSpec.of("POST", "/contacts/suppressions/batch")
                        .body(body)
                        .idempotencyKey(idempotencyKey)
                        .build(),
                SuppressionBatchCreateResult.class);
    }

    /** Bulk-removes 1 to 100 suppressions by id in one call. Each id is gated like the single delete. */
    public SuppressionBatchDeleteResult batchRemove(List<String> ids) {
        return batchRemove(ids, null);
    }

    /**
     * Bulk-removes 1 to 100 suppressions by id, sending {@code idempotencyKey} as the
     * {@code Idempotency-Key} header.
     *
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public SuppressionBatchDeleteResult batchRemove(List<String> ids, String idempotencyKey) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ids", ids);
        return http.request(
                RequestSpec.of("POST", "/contacts/suppressions/batch-remove")
                        .body(body)
                        .idempotencyKey(idempotencyKey)
                        .build(),
                SuppressionBatchDeleteResult.class);
    }

    /** Removes a suppression by id, re-allowing communication to that identifier. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/contacts/suppressions/" + Uris.encodePathSegment(id)).build(),
                Deleted.class);
    }
}
