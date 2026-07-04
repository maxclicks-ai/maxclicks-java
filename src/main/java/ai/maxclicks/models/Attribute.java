package ai.maxclicks.models;

import java.util.Map;

/**
 * A schema attribute (base or custom). The {@code definition} is an open map whose
 * shape varies by attribute type; read it with the raw keys.
 *
 * @param id the attribute id for custom attributes, or {@code base:<key>} for base attributes
 */
public record Attribute(
        String id,
        String key,
        String label,
        String description,
        String sequence,
        Map<String, Object> definition,
        String integrationVendorName,
        String createdAt,
        String updatedAt) {}
