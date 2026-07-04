package ai.maxclicks;

import ai.maxclicks.models.Pagination;
import java.util.List;

/** The parsed contents of a single {@code {data, pagination}} response. */
public record RawPage<T>(List<T> data, Pagination pagination, List<String> warnings) {}
