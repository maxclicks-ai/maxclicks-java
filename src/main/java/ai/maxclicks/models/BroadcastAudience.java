package ai.maxclicks.models;

/**
 * A broadcast's resolved audience. {@code type} is one of {@code all}, {@code segment}, or
 * {@code custom filter}; the remaining fields are populated only for the matching type
 * ({@code segmentId} for {@code segment}; {@code requirements} and
 * {@code conditionDescriptionMarkdown} for {@code custom filter}).
 */
public record BroadcastAudience(
        String type, String segmentId, String requirements, String conditionDescriptionMarkdown) {}
