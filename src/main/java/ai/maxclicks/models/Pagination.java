package ai.maxclicks.models;

/** Pagination metadata returned alongside every paginated list. */
public record Pagination(int limit, int offset, long totalCount, boolean hasMore) {}
