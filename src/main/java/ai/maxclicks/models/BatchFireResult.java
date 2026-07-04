package ai.maxclicks.models;

import java.util.List;

/**
 * The result of a batch event fire. A {@code 422} response is a normal business
 * result here, not an error: it is parsed and returned like any other outcome.
 *
 * @param failedIndex present only on an {@code onError=abort} response, pointing at the first invalid item
 */
public record BatchFireResult(List<ItemResult> results, Summary summary, Integer failedIndex) {

    /** The outcome for a single event in the batch. */
    public record ItemResult(int index, String status, ApiErrorBody error) {}

    /** Aggregate counts for the batch. */
    public record Summary(int accepted, int failed) {}
}
