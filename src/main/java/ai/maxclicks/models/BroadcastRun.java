package ai.maxclicks.models;

/** A reduced broadcast run record, one per recipient contact. */
public record BroadcastRun(
        String id,
        String createdAt,
        String contactId,
        String contactEmail,
        BroadcastRunStatus status,
        String failureReason,
        Email email) {

    /** The email produced for this run, or {@code null} when none was created. */
    public record Email(
            String id,
            String sentAt,
            int opensCount,
            int clicksCount,
            boolean bounced,
            boolean complained) {}
}
