package ai.maxclicks.models;

import java.util.List;

/** A single execution of a workflow version, with its per-step history. */
public record WorkflowRun(
        String id,
        String createdAt,
        String updatedAt,
        String versionId,
        String status,
        String failureReason,
        List<WorkflowRunStepHistoryRecord> stepHistory) {}
