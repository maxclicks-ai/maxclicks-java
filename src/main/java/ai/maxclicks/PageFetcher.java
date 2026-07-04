package ai.maxclicks;

/** Fetches one page of results given pagination parameters. */
@FunctionalInterface
public interface PageFetcher<T> {

    RawPage<T> fetch(int limit, int offset);
}
