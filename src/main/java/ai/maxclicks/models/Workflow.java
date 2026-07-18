package ai.maxclicks.models;

/** An automated workflow: a graph of steps that runs when its trigger fires. */
public record Workflow(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String description,
        boolean paused,
        boolean isDirty,
        boolean published) {}
