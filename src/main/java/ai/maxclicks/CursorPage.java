package ai.maxclicks;

import ai.maxclicks.errors.MaxclicksException;
import ai.maxclicks.models.CursorPagination;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A single cursor-paginated page of results that also streams every item across
 * all pages. Used by {@code events.list}, whose archive is cursor-paginated rather
 * than offset-paginated.
 *
 * <pre>{@code
 * CursorPage<Event> page = mc.events().list("purchases");
 * page.data();            // this page's items
 * page.pagination();      // { limit, nextCursor, hasMore }
 * for (Event event : page) { ... }   // every item, auto-fetching pages
 * List<Event> all = page.all();       // every item as a list
 * }</pre>
 */
public final class CursorPage<T> implements Iterable<T> {

    private final List<T> data;
    private final CursorPagination pagination;
    private final List<String> warnings;
    private final CursorPageFetcher<T> fetcher;

    CursorPage(RawCursorPage<T> raw, CursorPageFetcher<T> fetcher) {
        this.data = raw.data();
        this.pagination = raw.pagination();
        this.warnings = raw.warnings();
        this.fetcher = fetcher;
    }

    /** The items on this page. */
    public List<T> data() {
        return data;
    }

    /** Cursor pagination metadata for this page. */
    public CursorPagination pagination() {
        return pagination;
    }

    /** Warnings the API returned for this page, or {@code null}. */
    public List<String> warnings() {
        return warnings;
    }

    /** Whether another page exists after this one. */
    public boolean hasNextPage() {
        return pagination.hasMore() && pagination.nextCursor() != null && !pagination.nextCursor().isEmpty();
    }

    /** Fetches the next page. Throws if there is none (guard with {@link #hasNextPage()}). */
    public CursorPage<T> nextPage() {
        if (!hasNextPage()) throw new MaxclicksException("There is no next page.", "no_next_page");
        return new CursorPage<>(fetcher.fetch(pagination.nextCursor(), pagination.limit()), fetcher);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private CursorPage<T> current = CursorPage.this;
            private int index = 0;

            @Override
            public boolean hasNext() {
                while (index >= current.data.size()) {
                    if (!current.hasNextPage()) return false;
                    current = current.nextPage();
                    index = 0;
                }
                return true;
            }

            @Override
            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                return current.data.get(index++);
            }
        };
    }

    /** Collects every item across every page into a single list. */
    public List<T> all() {
        List<T> items = new ArrayList<>();
        for (T item : this) items.add(item);
        return items;
    }

    /** A lazy stream over every item across every page. */
    public Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    /** Builds the first page from a fetcher, applying the caller's {@code limit}. */
    public static <T> CursorPage<T> first(CursorPageFetcher<T> fetcher, Integer limit) {
        return new CursorPage<>(fetcher.fetch(null, limit == null ? 50 : limit), fetcher);
    }
}
