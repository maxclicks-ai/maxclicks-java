package ai.maxclicks.models;

import java.util.List;

/**
 * An asynchronous import of contact or object records from an uploaded CSV. The {@code status} is
 * one of {@code pending}, {@code running}, {@code succeeded}, {@code partial}, {@code failed}, or
 * {@code canceled}.
 */
public record Import(
        String id,
        String createdAt,
        String schemaId,
        String schemaSlug,
        String fileName,
        long byteSize,
        String status,
        String failureReason,
        long rowCount,
        long successCount,
        long failureCount,
        long skippedFieldCount,
        List<ImportFailureSample> failureSamples,
        String failureLogUrl,
        String startedAt,
        String finishedAt) {}
