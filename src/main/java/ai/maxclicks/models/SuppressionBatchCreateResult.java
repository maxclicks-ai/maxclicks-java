package ai.maxclicks.models;

import java.util.List;

/**
 * The result of a batch suppression create. Each item is validated and processed independently:
 * an existing suppression for the same identifier and reason is reported as {@code exists} rather
 * than failing the item. This endpoint always responds {@code 200}.
 */
public record SuppressionBatchCreateResult(List<Item> results, Summary summary) {

    /**
     * The outcome for a single suppression in the batch. The suppression fields are populated when
     * {@code status} is {@code created} or {@code exists}; {@code error} is populated when
     * {@code status} is {@code failed}.
     */
    public record Item(
            int index,
            String status,
            ApiErrorBody error,
            String id,
            String createdAt,
            String communicationChannel,
            SuppressionReason reason,
            String notes,
            String scope,
            String identifierHash,
            Integer affectedContactCount) {}

    /** Aggregate counts for the batch. */
    public record Summary(int created, int exists, int failed) {}
}
