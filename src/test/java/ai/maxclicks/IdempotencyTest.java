package ai.maxclicks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.maxclicks.errors.MaxclicksConnectionException;
import ai.maxclicks.errors.MaxclicksServerException;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.TransportRequest;
import ai.maxclicks.models.SuppressionCreateReason;
import ai.maxclicks.models.SuppressionInput;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * The spec declares {@code Idempotency-Key} on exactly seven write operations:
 * records.create, records.upsert, suppressions.batchCreate, suppressions.batchRemove,
 * broadcasts.send, templates.send, and workflows.trigger. Each is asserted here, along
 * with the retry-safety rules the key participates in.
 */
class IdempotencyTest {

    private final List<Long> sleeps = new ArrayList<>();

    private Maxclicks client(StubTransport transport) {
        MaxclicksConfig config = new MaxclicksConfig(
                "sk_test", "https://api.test/v1", Duration.ofSeconds(60), 3, transport, Map.of(), null);
        return Maxclicks.fromRestClient(new RestClient(config, sleeps::add, () -> 0.0, () -> 0L));
    }

    private static String keyOf(TransportRequest request) {
        return request.headers().get("Idempotency-Key");
    }

    private static StubTransport ok(String body) {
        return new StubTransport().enqueue(200, body);
    }

    private static final String RECORD_BODY = "{\"data\":{\"id\":\"r1\"}}";
    private static final String BROADCAST_BODY = "{\"data\":{\"id\":\"b1\"}}";
    private static final String SEND_BODY = "{\"data\":{\"emailId\":\"em1\",\"status\":\"sent\",\"error\":null}}";
    private static final String BATCH_CREATE_BODY =
            "{\"data\":{\"results\":[],\"summary\":{\"created\":0,\"exists\":0,\"failed\":0}}}";
    private static final String BATCH_DELETE_BODY =
            "{\"data\":{\"results\":[],\"summary\":{\"removed\":0,\"failed\":0}}}";

    @Test
    void recordsCreateSendsKey() {
        StubTransport transport = ok(RECORD_BODY);
        client(transport).records().create("students", Map.of("email", "a@b.com"), "key-create");
        assertEquals("key-create", keyOf(transport.requests.get(0)));
    }

    @Test
    void recordsUpsertSendsKey() {
        StubTransport transport = ok(RECORD_BODY);
        client(transport).records().upsert("students", Map.of("email", "a@b.com"), "key-upsert");
        assertEquals("key-upsert", keyOf(transport.requests.get(0)));
    }

    @Test
    void suppressionsBatchCreateSendsKey() {
        StubTransport transport = ok(BATCH_CREATE_BODY);
        client(transport)
                .suppressions()
                .batchCreate(List.of(SuppressionInput.of("a@b.com", SuppressionCreateReason.MANUAL)), "key-batch");
        assertEquals("key-batch", keyOf(transport.requests.get(0)));
    }

    @Test
    void suppressionsBatchRemoveSendsKey() {
        StubTransport transport = ok(BATCH_DELETE_BODY);
        client(transport).suppressions().batchRemove(List.of("sup1"), "key-batch-remove");
        assertEquals("key-batch-remove", keyOf(transport.requests.get(0)));
    }

    @Test
    void broadcastsSendSendsKey() {
        StubTransport transport = ok(BROADCAST_BODY);
        client(transport).broadcasts().send("b1", null, "key-broadcast");
        assertEquals("key-broadcast", keyOf(transport.requests.get(0)));
    }

    @Test
    void broadcastsScheduledSendSendsKeyAndBody() {
        StubTransport transport = ok(BROADCAST_BODY);
        client(transport).broadcasts().send("b1", "2026-09-01T10:00:00Z", "key-scheduled");
        assertEquals("key-scheduled", keyOf(transport.requests.get(0)));
        assertTrue(transport.requests.get(0).body().contains("scheduledFor"));
    }

    @Test
    void templatesSendSendsKey() {
        StubTransport transport = ok(SEND_BODY);
        client(transport).templates().send("tmpl_1", Map.of("contact", Map.of("email", "a@b.com")), "key-template");
        assertEquals("key-template", keyOf(transport.requests.get(0)));
    }

    @Test
    void workflowsTriggerSendsKey() {
        StubTransport transport = ok("{}");
        client(transport).workflows().trigger("ref_1", Map.of("k", "v"), "key-workflow");
        assertEquals("key-workflow", keyOf(transport.requests.get(0)));
    }

    @Test
    void noKeyMeansNoHeader() {
        StubTransport transport = new StubTransport()
                .enqueue(200, RECORD_BODY)
                .enqueue(200, SEND_BODY)
                .enqueue(200, BROADCAST_BODY);
        Maxclicks client = client(transport);
        client.records().create("students", Map.of("email", "a@b.com"));
        client.templates().send("tmpl_1", Map.of("contact", Map.of("email", "a@b.com")));
        client.broadcasts().send("b1");
        for (TransportRequest request : transport.requests) {
            assertFalse(request.headers().containsKey("Idempotency-Key"), request.url());
        }
    }

    @Test
    void blankKeyIsTreatedAsAbsent() {
        StubTransport transport = ok(RECORD_BODY);
        client(transport).records().create("students", Map.of("email", "a@b.com"), "   ");
        assertFalse(transport.requests.get(0).headers().containsKey("Idempotency-Key"));
    }

    @Test
    void keyIsPerRequestNotPerClient() {
        StubTransport transport = new StubTransport()
                .enqueue(200, RECORD_BODY)
                .enqueue(200, RECORD_BODY)
                .enqueue(200, RECORD_BODY);
        Maxclicks client = client(transport);
        client.records().create("students", Map.of("email", "a@b.com"), "key-one");
        client.records().create("students", Map.of("email", "c@d.com"), "key-two");
        client.records().create("students", Map.of("email", "e@f.com"));
        assertEquals("key-one", keyOf(transport.requests.get(0)));
        assertEquals("key-two", keyOf(transport.requests.get(1)));
        assertFalse(transport.requests.get(2).headers().containsKey("Idempotency-Key"));
    }

    @Test
    void readIsRetriedOnTransportError() {
        StubTransport transport = new StubTransport()
                .enqueueFailure(new IOException("connection reset"))
                .enqueue(200, "{\"data\":[],\"pagination\":{\"limit\":50,\"offset\":0,\"totalCount\":0,\"hasMore\":false}}");
        client(transport).records().list("students").data();
        assertEquals(2, transport.requests.size());
        assertEquals("GET", transport.requests.get(0).method());
    }

    @Test
    void readIsRetriedOnServerError() {
        StubTransport transport = new StubTransport()
                .enqueue(503, "{\"error\":{\"message\":\"unavailable\"}}")
                .enqueue(200, "{\"data\":{\"id\":\"r1\"}}");
        client(transport).records().get("students", "r1");
        assertEquals(2, transport.requests.size());
    }

    @Test
    void keylessWriteIsNotRetriedOnTransportError() {
        StubTransport transport = new StubTransport()
                .enqueueFailure(new IOException("connection reset"))
                .enqueue(200, SEND_BODY);
        assertThrows(
                MaxclicksConnectionException.class,
                () -> client(transport).templates().send("tmpl_1", Map.of("contact", Map.of("email", "a@b.com"))));
        assertEquals(1, transport.requests.size());
        assertTrue(sleeps.isEmpty());
    }

    @Test
    void keylessWriteIsNotRetriedOnServerError() {
        StubTransport transport = new StubTransport()
                .enqueue(500, "{\"error\":{\"message\":\"boom\"}}")
                .enqueue(200, RECORD_BODY);
        assertThrows(
                MaxclicksServerException.class,
                () -> client(transport).records().create("students", Map.of("email", "a@b.com")));
        assertEquals(1, transport.requests.size());
    }

    @Test
    void keyedWriteIsRetriedOnTransportError() {
        StubTransport transport = new StubTransport()
                .enqueueFailure(new IOException("connection reset"))
                .enqueue(200, SEND_BODY);
        client(transport).templates().send("tmpl_1", Map.of("contact", Map.of("email", "a@b.com")), "key-retry");
        assertEquals(2, transport.requests.size());
        assertEquals("key-retry", keyOf(transport.requests.get(0)));
        assertEquals("key-retry", keyOf(transport.requests.get(1)));
    }

    @Test
    void keyedWriteIsRetriedOnServerError() {
        StubTransport transport = new StubTransport()
                .enqueue(502, "{\"error\":{\"message\":\"bad gateway\"}}")
                .enqueue(200, RECORD_BODY);
        client(transport).records().create("students", Map.of("email", "a@b.com"), "key-500");
        assertEquals(2, transport.requests.size());
        assertEquals("key-500", keyOf(transport.requests.get(1)));
    }

    @Test
    void keylessWriteIsStillRetriedOnRateLimit() {
        StubTransport transport = new StubTransport()
                .enqueue(429, Map.of("content-type", "application/json", "retry-after", "0"), "{\"error\":{\"message\":\"slow\"}}")
                .enqueue(200, RECORD_BODY);
        client(transport).records().create("students", Map.of("email", "a@b.com"));
        assertEquals(2, transport.requests.size());
    }
}
