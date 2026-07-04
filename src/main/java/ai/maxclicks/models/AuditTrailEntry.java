package ai.maxclicks.models;

import java.util.List;

/** One consent audit-trail record for a contact. State/level/actor are open string unions. */
public record AuditTrailEntry(
        String id,
        String createdAt,
        String communicationChannel,
        List<String> communicationTopicIds,
        String eventType,
        String state,
        String optInLevel,
        String actorType,
        String actorIdentifier,
        Object context) {}
