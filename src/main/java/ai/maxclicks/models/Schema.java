package ai.maxclicks.models;

/** A schema definition describing a contact, object, or event record shape. */
public record Schema(
        String id,
        SchemaType type,
        String slug,
        String name,
        String namePlural,
        String description,
        String integrationVendorName,
        int attributeCount,
        String createdAt,
        String updatedAt) {}
