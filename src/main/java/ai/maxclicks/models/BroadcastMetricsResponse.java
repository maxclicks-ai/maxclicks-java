package ai.maxclicks.models;

/** A broadcast's aggregated metrics. {@code email} is {@code null} when the broadcast has no email content yet. */
public record BroadcastMetricsResponse(EmailAggregatedMetrics email) {}
