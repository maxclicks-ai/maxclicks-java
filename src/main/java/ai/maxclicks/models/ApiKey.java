package ai.maxclicks.models;

/** An API key, with a masked preview of its value ({@code keyDisplay}) but never the plaintext. */
public record ApiKey(
        String id,
        String createdAt,
        String name,
        String keyDisplay,
        String spaceId,
        String createdViaApiKeyId) {}
