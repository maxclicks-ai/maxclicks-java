package ai.maxclicks.models;

import java.util.List;

/**
 * The result of a batch suppression removal. Each id is gated exactly like the single delete (must
 * belong to the caller's space; reason must be {@code manual} or {@code legal}). This endpoint
 * always responds {@code 200}.
 */
public record SuppressionBatchDeleteResult(List<Item> results, Summary summary) {

    /**
     * The outcome for a single id in the batch. {@code error} is populated when {@code status} is
     * {@code failed}.
     */
    public record Item(int index, String status, ApiErrorBody error) {}

    /** Aggregate counts for the batch. */
    public record Summary(int removed, int failed) {}
}
