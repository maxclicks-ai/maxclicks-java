package ai.maxclicks.models;

/**
 * A named contact filter over a single contact schema. The generated expression is
 * never returned; {@code conditionDescriptionMarkdown} describes it in human-readable
 * form. {@code matchingCount} is present only right after a create or a requirements
 * update, and is not kept in sync afterward (call {@code count} for the current value).
 */
public record Segment(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String description,
        String contactSchemaId,
        String contactSchemaSlug,
        String requirements,
        String conditionDescriptionMarkdown,
        String integrationVendorName,
        Long matchingCount) {}
