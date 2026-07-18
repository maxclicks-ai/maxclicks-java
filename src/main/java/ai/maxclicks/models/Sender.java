package ai.maxclicks.models;

/** A saved sender profile. {@code email} is {@code code}@domain, derived server-side. */
public record Sender(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String description,
        String code,
        String domainId,
        String email) {}
