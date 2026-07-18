package ai.maxclicks.resources;

import ai.maxclicks.CursorPage;
import ai.maxclicks.CursorPageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.BatchErrorMode;
import ai.maxclicks.models.BatchFireResult;
import ai.maxclicks.models.Event;
import ai.maxclicks.models.FireResult;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Fire trigger events and read them back. */
public final class EventsResource {

    private final RestClient http;

    public EventsResource(RestClient http) {
        this.http = http;
    }

    /** Fires a single event of the given event schema (async fire-and-forget). */
    public FireResult fire(String schema, Map<String, ?> input) {
        return http.request(
                RequestSpec.of("POST", "/events/" + Uris.encodePathSegment(schema)).body(input).build(),
                FireResult.class);
    }

    /** Fires a batch of events of one schema, validating every item (the {@code continue} mode). */
    public BatchFireResult fireBatch(String schema, List<? extends Map<String, ?>> events) {
        return fireBatch(schema, events, null);
    }

    /**
     * Fires a batch of events of one schema. A {@code 422} response is a normal
     * business result and is parsed and returned, not thrown.
     *
     * @param onError {@code continue} (default) validates all items; {@code abort} stops at the first invalid item
     */
    public BatchFireResult fireBatch(String schema, List<? extends Map<String, ?>> events, BatchErrorMode onError) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("events", events);
        if (onError != null) body.put("onError", onError.wire());
        return http.request(
                RequestSpec.of("POST", "/events/" + Uris.encodePathSegment(schema) + "/batch")
                        .body(body)
                        .acceptStatuses(422)
                        .build(),
                BatchFireResult.class);
    }

    /** Fetches one previously-fired event by its platform id. */
    public Event get(String id) {
        return http.request(
                RequestSpec.of("GET", "/events/" + Uris.encodePathSegment(id)).build(), Event.class);
    }

    /** Lists a schema's event history, newest first, over the default 7-day window. Cursor-paginated. */
    public CursorPage<Event> list(String schema) {
        return list(schema, null, null, null);
    }

    /**
     * Lists a schema's event history, newest first, from the ClickHouse-backed archive. Cursor-paginated.
     *
     * @param schema the event schema id or slug
     * @param from   start of the time range (ISO 8601), or {@code null} for 7 days before {@code to}
     * @param to     end of the time range (ISO 8601), or {@code null} for now
     * @param limit  page size (1..200, default 50), or {@code null}
     */
    public CursorPage<Event> list(String schema, String from, String to, Integer limit) {
        CursorPageFetcher<Event> fetcher = (cursor, pageLimit) -> http.requestCursorPage(
                RequestSpec.of("GET", "/events")
                        .query("schema", schema)
                        .query("from", from)
                        .query("to", to)
                        .query("cursor", cursor)
                        .query("limit", pageLimit)
                        .build(),
                Event.class);
        return CursorPage.first(fetcher, limit);
    }
}
