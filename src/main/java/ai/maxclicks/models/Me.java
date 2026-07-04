package ai.maxclicks.models;

/** The identity of the calling API key: the key, its owner, the bound space, and the caller's role. */
public record Me(ApiKey apiKey, User user, Space space, Role role) {

    public record ApiKey(String id, String name, String keyDisplay, String createdAt) {}

    public record User(String id, String email, String name) {}

    public record Space(String id, String slug, String name) {}

    public record Role(String name, String label, String description) {}
}
