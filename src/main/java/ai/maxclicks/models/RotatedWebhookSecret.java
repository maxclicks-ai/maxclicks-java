package ai.maxclicks.models;

/** The result of rotating a webhook's signing secret. */
public record RotatedWebhookSecret(String id, String signatureVerificationSecret, String updatedAt) {}
