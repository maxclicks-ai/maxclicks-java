package ai.maxclicks.models;

/** One entry in a workflow run's step history: when it entered and left a step. */
public record WorkflowRunStepHistoryRecord(
        String stepId,
        String stepLabel,
        String slotKey,
        String enteredAt,
        String leftAt,
        String failureReason) {}
