package ai.maxclicks.models;

/** Aggregated email delivery and engagement counts for a contact. */
public record EmailStatistics(
        int sent,
        int delivered,
        int bounced,
        int complained,
        int unsubscribed,
        int uniqueOpens,
        int uniqueClicks) {}
