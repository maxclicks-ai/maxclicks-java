package ai.maxclicks.models;

/** Aggregated email lifecycle counts across a broadcast's sends. */
public record EmailAggregatedMetrics(
        long sent,
        long delivered,
        long bounced,
        long deliveryDelays,
        long rejected,
        long failed,
        long complained,
        long unsubscribed,
        long opens,
        long uniqueOpens,
        long clicks,
        long uniqueClicks) {}
