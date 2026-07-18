package ai.maxclicks.models;

/**
 * The result of generating a {@code custom filter} audience: the persisted audience and a live
 * count of matching contacts at generation time (not kept in sync afterward).
 */
public record BroadcastAudienceGenerateResponse(BroadcastAudience audience, long matchingCount) {}
