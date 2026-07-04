package ai.maxclicks.models;

/**
 * The outcome of a public form submission: either a created contact id, or a
 * {@code verification_pending} status when the form requires double opt-in.
 */
public record FormSubmissionResult(String contactId, String status) {

    /** Whether the submission is awaiting double opt-in confirmation. */
    public boolean isVerificationPending() {
        return "verification_pending".equals(status);
    }
}
