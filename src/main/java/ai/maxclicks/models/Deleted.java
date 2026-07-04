package ai.maxclicks.models;

/** Echoed by every delete endpoint. */
public record Deleted(String id, boolean deleted) {}
