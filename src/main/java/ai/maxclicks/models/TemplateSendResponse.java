package ai.maxclicks.models;

/**
 * The outcome of a synchronous template send. {@code status} is {@code sent},
 * {@code failed}, or {@code null}. On a genuine send failure {@code status} is
 * {@code failed} and {@code error} carries a generic message (the real failure detail
 * stays server-side); pre-send validation and eligibility failures throw instead.
 */
public record TemplateSendResponse(String emailId, String status, String error) {}
