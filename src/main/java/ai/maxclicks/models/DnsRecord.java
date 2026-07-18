package ai.maxclicks.models;

/**
 * A DNS record the domain needs, with its live-checked status
 * ({@code not started}, {@code pending}, {@code success}, {@code failed}, {@code temporary failure}).
 */
public record DnsRecord(String type, String name, String value, Integer priority, String status) {}
