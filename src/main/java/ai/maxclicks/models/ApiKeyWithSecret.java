package ai.maxclicks.models;

/**
 * An API key returned by {@code create}, including the plaintext {@code key}.
 * The plaintext key is shown exactly once and never returned again.
 */
public record ApiKeyWithSecret(
        String id,
        String createdAt,
        String name,
        String keyDisplay,
        String spaceId,
        String createdViaApiKeyId,
        String key) {}
