package ai.maxclicks.models;

import java.util.List;

/**
 * A sending domain. The {@code records} list of DNS records is present on get, create, and verify,
 * and omitted (left {@code null}) on list.
 */
public record Domain(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String customReturnPath,
        boolean verificationStarted,
        boolean verifiedForSending,
        List<DnsRecord> records) {}
