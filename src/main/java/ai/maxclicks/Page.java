package ai.maxclicks;

import ai.maxclicks.errors.MaxclicksException;
import ai.maxclicks.models.Pagination;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A single page of results that also streams every item across all pages.
 *
 * <pre>{@code
 * Page<MaxclicksRecord> page = mc.records().list("students");
 * page.data();            // this page's items
 * page.pagination();      // { limit, offset, totalCount, hasMore }
 * for (MaxclicksRecord record : page) { ... }   // every item, auto-fetching pages
 * List<MaxclicksRecord> all = page.all();        // every item as a list
 * }</pre>
 */
public final class Page<T> implements Iterable<T> {

    /** The maximum offset the API accepts; auto-pagination stops before exceeding it. */
    static final int MAX_OFFSET = 10_000;

    private final List<T> data;
    private final Pagination pagination;
    private final List<String> warnings;
    private final PageFetcher<T> fetcher;

    Page(RawPage<T> raw, PageFetcher<T> fetcher) {
        this.data = raw.data();
        this.pagination = raw.pagination();
        this.warnings = raw.warnings();
        this.fetcher = fetcher;
    }

    /** The items on this page. */
    public List<T> data() {
        return data;
    }

    /** Pagination metadata for this page. */
    public Pagination pagination() {
        return pagination;
    }

    /** Warnings the API returned for this page, or {@code null}. */
    public List<String> warnings() {
        return warnings;
    }

    /** Whether another page exists after this one. */
    public boolean hasNextPage() {
        if (!pagination.hasMore() || data.isEmpty()) return false;
        return pagination.offset() + data.size() <= MAX_OFFSET;
    }

    /** Fetches the next page. Throws if there is none (guard with {@link #hasNextPage()}). */
    public Page<T> nextPage() {
        if (!hasNextPage()) throw new MaxclicksException("There is no next page.", "no_next_page");
        int nextOffset = pagination.offset() + data.size();
        return new Page<>(fetcher.fetch(pagination.limit(), nextOffset), fetcher);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Page<T> current = Page.this;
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

    /** Builds the first page from a fetcher, applying the caller's {@code limit}/{@code offset}. */
    public static <T> Page<T> first(PageFetcher<T> fetcher, Integer limit, Integer offset) {
        return new Page<>(fetcher.fetch(limit == null ? 50 : limit, offset == null ? 0 : offset), fetcher);
    }
}
