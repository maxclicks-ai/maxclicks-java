package ai.maxclicks;

import ai.maxclicks.models.CursorPagination;
import java.util.List;

/** The parsed contents of a single {@code {data, pagination}} cursor-paginated response. */
public record RawCursorPage<T>(List<T> data, CursorPagination pagination, List<String> warnings) {}
