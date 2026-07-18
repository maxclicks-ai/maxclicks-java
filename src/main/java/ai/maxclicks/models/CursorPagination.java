package ai.maxclicks.models;

/** Cursor pagination metadata, returned only by {@code events.list}. */
public record CursorPagination(int limit, String nextCursor, boolean hasMore) {}
