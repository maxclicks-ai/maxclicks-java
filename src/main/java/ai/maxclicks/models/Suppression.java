package ai.maxclicks.models;

/**
 * A suppression (do-not-contact) record for an email identifier. The raw identifier is
 * never returned, only its {@code identifierHash}. {@code affectedContactCount} is present
 * only on {@code create} and {@code batchCreate} responses.
 */
public record Suppression(
        String id,
        String createdAt,
        String communicationChannel,
        SuppressionReason reason,
        String notes,
        String scope,
        String identifierHash,
        Integer affectedContactCount) {}
