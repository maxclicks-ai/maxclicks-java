package ai.maxclicks.models;

/**
 * A broadcast: a one-shot mass send to a contact schema's audience. Its email content is a 1:1
 * owned copy summarized only by {@code hasContent}; the raw content is never returned.
 */
public record Broadcast(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String description,
        String contactSchemaId,
        String contactSchemaSlug,
        BroadcastSchedulingStatus schedulingStatus,
        String scheduledFor,
        String sendingStartedAt,
        String sendingFinishedAt,
        String failureReason,
        BroadcastAudience audience,
        boolean hasContent) {}
