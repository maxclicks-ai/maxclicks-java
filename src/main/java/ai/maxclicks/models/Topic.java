package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A communication topic contacts can subscribe to, scoped to a channel. */
public record Topic(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String description,
        BadgeColor color,
        CommunicationChannel channel,
        @JsonProperty("private") boolean isPrivate) {}
