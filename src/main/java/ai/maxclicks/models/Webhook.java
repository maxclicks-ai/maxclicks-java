package ai.maxclicks.models;

import java.util.List;
import java.util.Map;

/** An outgoing webhook subscription. The {@code condition} is an open map ({@code {type, ...}}). */
public record Webhook(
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
        String integrationVendorName) {}
