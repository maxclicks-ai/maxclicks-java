package ai.maxclicks.models;

/** A suppression (do-not-contact) record for an email identifier. */
public record Suppression(
        String id,
        String createdAt,
        String communicationChannel,
        SuppressionReason reason,
        String notes,
        int affectedContactCount) {}
