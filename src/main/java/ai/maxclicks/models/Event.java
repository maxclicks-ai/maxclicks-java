package ai.maxclicks.models;

/**
 * A fired event. Flat object carrying arbitrary custom payload keys alongside the
 * known fields; use {@link #get(String)} / {@link #fields()} for the payload.
 */
public final class Event extends OpenObject {

    public String id() {
        return getString("id");
    }

    public String schemaId() {
        return getString("schemaId");
    }

    public String schemaSlug() {
        return getString("schemaSlug");
    }

    public String eventId() {
        return getString("eventId");
    }

    public String createdAt() {
        return getString("createdAt");
    }
}
