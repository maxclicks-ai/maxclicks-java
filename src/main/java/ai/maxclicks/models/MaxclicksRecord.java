package ai.maxclicks.models;

import java.util.List;

/**
 * A contact or object record. Both kinds are flat objects that spread their custom
 * attribute values onto the top level, so this single type covers both; use
 * {@link #get(String)} / {@link #fields()} for custom keys, and the typed accessors
 * below for the well-known fields.
 */
public final class MaxclicksRecord extends OpenObject {

    public String id() {
        return getString("id");
    }

    public String schemaId() {
        return getString("schemaId");
    }

    public String schemaSlug() {
        return getString("schemaSlug");
    }

    // Contact fields ---------------------------------------------------------

    public String source() {
        return getString("source");
    }

    public String fullName() {
        return getString("fullName");
    }

    public String firstName() {
        return getString("firstName");
    }

    public String lastName() {
        return getString("lastName");
    }

    public String avatarUrl() {
        return getString("avatarUrl");
    }

    public String userId() {
        return getString("userId");
    }

    public String email() {
        return getString("email");
    }

    public String phone() {
        return getString("phone");
    }

    public List<Object> subscriptions() {
        return getList("subscriptions");
    }

    public List<Object> topicIds() {
        return getList("topicIds");
    }

    // Object fields ----------------------------------------------------------

    public String externalId() {
        return getString("externalId");
    }

    // Shared fields ----------------------------------------------------------

    public String notes() {
        return getString("notes");
    }

    public List<Object> tags() {
        return getList("tags");
    }

    public String createdAt() {
        return getString("createdAt");
    }

    public String updatedAt() {
        return getString("updatedAt");
    }
}
