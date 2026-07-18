package ai.maxclicks;

/** Fetches one cursor-paginated page of results given the cursor and page size. */
@FunctionalInterface
public interface CursorPageFetcher<T> {

    RawCursorPage<T> fetch(String cursor, int limit);
}
