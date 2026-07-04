package ai.maxclicks.models;

import java.util.List;
import java.util.Map;

/**
 * A webhook returned by {@code create} and {@code rotateSecret}, including the
 * signing secret. The secret is shown only on those two responses.
 */
public record WebhookWithSecret(
        String id,
        String createdAt,
        String updatedAt,
        String url,
        WebhookTrigger trigger,
        List<EmailEventType> emailEventTypes,
        String schemaId,
        Map<String, Object> condition,
        WebhookStatus status,
        long totalCalls,
        long failedCalls,
        long failedCallsInARow,
        String lastCalledAt,
        String lastCallErrorMessage,
        String integrationVendorName,
        String signatureVerificationSecret) {}
