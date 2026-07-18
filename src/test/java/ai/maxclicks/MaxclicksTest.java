package ai.maxclicks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.maxclicks.errors.MaxclicksBadRequestException;
import ai.maxclicks.errors.MaxclicksConnectionException;
import ai.maxclicks.errors.MaxclicksNotFoundException;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.models.BadgeColor;
import ai.maxclicks.models.BatchFireResult;
import ai.maxclicks.models.CommunicationChannel;
import ai.maxclicks.models.Domain;
import ai.maxclicks.models.DomainCreateParams;
import ai.maxclicks.models.Event;
import ai.maxclicks.models.FireResult;
import ai.maxclicks.models.MaxclicksRecord;
import ai.maxclicks.models.Me;
import ai.maxclicks.models.RedirectResult;
import ai.maxclicks.models.Schema;
import ai.maxclicks.models.SchemaCreateParams;
import ai.maxclicks.models.SchemaType;
import ai.maxclicks.models.SegmentCount;
import ai.maxclicks.models.SuppressionBatchCreateResult;
import ai.maxclicks.models.SuppressionCreateReason;
import ai.maxclicks.models.SuppressionInput;
import ai.maxclicks.models.SuppressionReason;
import ai.maxclicks.models.TemplateSendResponse;
import ai.maxclicks.models.Topic;
import ai.maxclicks.models.TopicCreateParams;
import ai.maxclicks.models.WebhookCreateParams;
import ai.maxclicks.models.WebhookTrigger;
import ai.maxclicks.models.WebhookWithSecret;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class MaxclicksTest {

    private final List<Long> sleeps = new ArrayList<>();

    private Maxclicks client(StubTransport transport) {
        MaxclicksConfig config = new MaxclicksConfig(
                "sk_test", "https://api.test/v1", Duration.ofSeconds(60), 3, transport, Map.of(), null);
        RestClient http = new RestClient(config, sleeps::add, () -> 0.0, () -> 0L);
        return Maxclicks.fromRestClient(http);
    }

    private Maxclicks client(StubTransport transport, OnWarning onWarning) {
        MaxclicksConfig config = new MaxclicksConfig(
                "sk_test", "https://api.test/v1", Duration.ofSeconds(60), 3, transport, Map.of(), onWarning);
        RestClient http = new RestClient(config, sleeps::add, () -> 0.0, () -> 0L);
        return Maxclicks.fromRestClient(http);
    }

    @Test
    void meUnwrapsDataEnvelope() {
        StubTransport transport = new StubTransport()
                .enqueue(200, "{\"data\":{\"apiKey\":{\"id\":\"k1\",\"name\":null,\"keyDisplay\":\"sk_...abc\",\"createdAt\":\"2026-01-01\"},"
                        + "\"user\":{\"id\":\"u1\",\"email\":\"a@b.com\",\"name\":\"Ada\"},"
                        + "\"space\":{\"id\":\"s1\",\"slug\":\"acme\",\"name\":\"Acme\"},"
                        + "\"role\":{\"name\":\"admin\",\"label\":\"Admin\",\"description\":\"d\"}}}");
        Me me = client(transport).me();
        assertEquals("k1", me.apiKey().id());
        assertEquals("a@b.com", me.user().email());
        assertEquals("acme", me.space().slug());
        assertTrue(transport.requests.get(0).headers().containsKey("Authorization"));
        assertEquals("Bearer sk_test", transport.requests.get(0).headers().get("Authorization"));
    }

    @Test
    void recordPreservesCustomKeys() {
        StubTransport transport = new StubTransport()
                .enqueue(201, "{\"data\":{\"id\":\"r1\",\"schemaId\":\"s1\",\"email\":\"a@b.com\",\"loyaltyTier\":\"gold\",\"points\":42}}");
        MaxclicksRecord record = client(transport).records().create("students", Map.of("email", "a@b.com"));
        assertEquals("r1", record.id());
        assertEquals("a@b.com", record.email());
        assertEquals("gold", record.getString("loyaltyTier"));
        assertEquals(42, record.getNumber("points").intValue());
    }

    @Test
    void listAutoPaginatesAcrossPages() {
        StubTransport transport = new StubTransport()
                .enqueue(200, "{\"data\":[{\"id\":\"a\"},{\"id\":\"b\"}],\"pagination\":{\"limit\":2,\"offset\":0,\"totalCount\":3,\"hasMore\":true}}")
                .enqueue(200, "{\"data\":[{\"id\":\"c\"}],\"pagination\":{\"limit\":2,\"offset\":2,\"totalCount\":3,\"hasMore\":false}}");
        Page<Schema> page = client(transport).schemas().list(null, 2, 0);
        List<String> ids = new ArrayList<>();
        for (Schema schema : page) ids.add(schema.id());
        assertEquals(List.of("a", "b", "c"), ids);
    }

    @Test
    void notFoundMapsToTypedError() {
        StubTransport transport = new StubTransport()
                .enqueue(404, "{\"error\":{\"type\":\"invalid_request_error\",\"code\":\"schema_not_found\",\"message\":\"No such schema.\"}}");
        MaxclicksNotFoundException error =
                assertThrows(MaxclicksNotFoundException.class, () -> client(transport).schemas().get("nope"));
        assertEquals(404, error.statusCode());
        assertEquals("schema_not_found", error.code());
        assertEquals("No such schema.", error.getMessage());
    }

    @Test
    void retriesRateLimitThenSucceeds() {
        StubTransport transport = new StubTransport()
                .enqueue(429, Map.of("content-type", "application/json", "retry-after", "0"), "{\"error\":{\"message\":\"slow down\"}}")
                .enqueue(200, "{\"data\":{\"accepted\":1}}");
        FireResult result = client(transport).events().fire("purchase", Map.of("eventId", "e1"));
        assertEquals(1, result.accepted());
        assertEquals(2, transport.requests.size());
        assertEquals(1, sleeps.size());
    }

    @Test
    void retriesTransportErrors() {
        StubTransport transport = new StubTransport()
                .enqueueFailure(new IOException("connection reset"))
                .enqueue(200, "{\"data\":{\"accepted\":1}}");
        FireResult result = client(transport).events().fire("purchase", Map.of());
        assertEquals(1, result.accepted());
        assertEquals(2, transport.requests.size());
    }

    @Test
    void exhaustedRetriesThrowConnectionError() {
        StubTransport transport = new StubTransport()
                .enqueueFailure(new IOException("reset"))
                .enqueueFailure(new IOException("reset"))
                .enqueueFailure(new IOException("reset"))
                .enqueueFailure(new IOException("reset"));
        assertThrows(MaxclicksConnectionException.class, () -> client(transport).events().fire("purchase", Map.of()));
    }

    @Test
    void batchFire422IsNormalResult() {
        StubTransport transport = new StubTransport()
                .enqueue(422, "{\"data\":{\"results\":[{\"index\":0,\"status\":\"failed\",\"error\":{\"type\":\"invalid_request_error\",\"code\":\"bad\",\"message\":\"nope\"}}],"
                        + "\"summary\":{\"accepted\":0,\"failed\":1},\"failedIndex\":0}}");
        BatchFireResult result =
                client(transport).events().fireBatch("purchase", List.of(Map.of("eventId", "e1")));
        assertEquals(1, result.summary().failed());
        assertEquals(0, result.failedIndex());
        assertEquals("nope", result.results().get(0).error().message());
    }

    @Test
    void warningsFromHeaderInvokeCallback() {
        AtomicInteger calls = new AtomicInteger();
        List<String> captured = new ArrayList<>();
        OnWarning onWarning = (warnings, context) -> {
            calls.incrementAndGet();
            captured.addAll(warnings);
        };
        StubTransport transport = new StubTransport()
                .enqueue(200, Map.of("maxclicks-warning-message", "line%20one%0Aline%20two"), "{}");
        client(transport, onWarning).templates().send("tmpl_1", Map.of("contact", Map.of("email", "a@b.com")));
        assertEquals(1, calls.get());
        assertEquals(List.of("line one", "line two"), captured);
    }

    @Test
    void workflowTriggerMapsPlainTextError() {
        StubTransport transport = new StubTransport()
                .enqueue(400, Map.of("content-type", "text/plain"), "workflow reference not found");
        MaxclicksBadRequestException error = assertThrows(
                MaxclicksBadRequestException.class, () -> client(transport).workflows().trigger("ref_1", Map.of("k", "v")));
        assertEquals("workflow reference not found", error.getMessage());
        assertNull(error.code());
    }

    @Test
    void unsubscribeReturnsRedirectAndSkipsAuth() {
        StubTransport transport = new StubTransport().enqueue(200, Map.of(), "");
        RedirectResult result = client(transport).emails().unsubscribeOneClick("email_1");
        assertEquals(200, result.status());
        assertFalse(transport.requests.get(0).headers().containsKey("Authorization"));
        assertEquals("application/x-www-form-urlencoded", transport.requests.get(0).headers().get("Content-Type"));
    }

    @Test
    void confirmDoubleOptInFollowsDirect302ViaLocationHeader() {
        StubTransport transport = new StubTransport()
                .enqueue(302, Map.of("location", "https://acme.test/thanks"), "");
        RedirectResult result = client(transport).forms().confirmDoubleOptIn("form_1", "tok_1");
        assertEquals(302, result.status());
        assertEquals("https://acme.test/thanks", result.redirectUrl());
        assertFalse(transport.requests.get(0).headers().containsKey("Authorization"));
    }

    @Test
    void webhookCreateReturnsSecret() {
        StubTransport transport = new StubTransport()
                .enqueue(201, "{\"data\":{\"id\":\"wh1\",\"url\":\"https://x.test/hook\",\"trigger\":\"event fired\","
                        + "\"emailEventTypes\":[],\"schemaId\":\"s1\",\"condition\":{\"type\":\"none\"},\"status\":\"live\","
                        + "\"totalCalls\":0,\"failedCalls\":0,\"failedCallsInARow\":0,\"signatureVerificationSecret\":\"whsec_abc\"}}");
        WebhookWithSecret webhook = client(transport)
                .webhooks()
                .create(WebhookCreateParams.builder("https://x.test/hook", WebhookTrigger.EVENT_FIRED)
                        .schemaId("s1")
                        .build());
        assertEquals("whsec_abc", webhook.signatureVerificationSecret());
        assertEquals(WebhookTrigger.EVENT_FIRED, webhook.trigger());
        assertTrue(transport.requests.get(0).body().contains("event fired"));
    }

    @Test
    void schemasCreateSerializesBuilderBody() {
        StubTransport transport = new StubTransport()
                .enqueue(201, "{\"data\":{\"id\":\"sc1\",\"type\":\"contact\",\"slug\":\"student\",\"name\":\"Student\","
                        + "\"namePlural\":\"Students\",\"description\":null,\"integrationVendorName\":null,"
                        + "\"attributeCount\":0,\"createdAt\":\"2026-01-01\",\"updatedAt\":\"2026-01-01\"}}");
        Schema schema = client(transport)
                .schemas()
                .create(SchemaCreateParams.builder(SchemaType.CONTACT, "Student", "Students", "student").build());
        assertEquals("sc1", schema.id());
        assertEquals(SchemaType.CONTACT, schema.type());
        assertEquals("POST", transport.requests.get(0).method());
        assertTrue(transport.requests.get(0).url().endsWith("/schemas"));
        assertTrue(transport.requests.get(0).body().contains("\"type\":\"contact\""));
        assertTrue(transport.requests.get(0).body().contains("\"slug\":\"student\""));
    }

    @Test
    void domainsCreateReturnsDomainWithDnsRecords() {
        StubTransport transport = new StubTransport()
                .enqueue(201, "{\"data\":{\"id\":\"dom1\",\"createdAt\":\"2026-01-01\",\"updatedAt\":\"2026-01-01\","
                        + "\"name\":\"mail.acme.com\",\"customReturnPath\":\"send\",\"verificationStarted\":true,"
                        + "\"verifiedForSending\":false,\"records\":[{\"type\":\"CNAME\",\"name\":\"x._domainkey\","
                        + "\"value\":\"y.dkim\",\"priority\":null,\"status\":\"pending\"}]}}");
        Domain domain = client(transport).domains().create(DomainCreateParams.builder("mail.acme.com").build());
        assertEquals("dom1", domain.id());
        assertEquals("mail.acme.com", domain.name());
        assertFalse(domain.verifiedForSending());
        assertEquals(1, domain.records().size());
        assertEquals("pending", domain.records().get(0).status());
        assertEquals("POST", transport.requests.get(0).method());
        assertTrue(transport.requests.get(0).url().endsWith("/domains"));
        assertTrue(transport.requests.get(0).body().contains("mail.acme.com"));
    }

    @Test
    void eventsListCursorPaginatesAcrossPages() {
        StubTransport transport = new StubTransport()
                .enqueue(200, "{\"data\":[{\"id\":\"e1\"},{\"id\":\"e2\"}],"
                        + "\"pagination\":{\"limit\":2,\"nextCursor\":\"cur2\",\"hasMore\":true}}")
                .enqueue(200, "{\"data\":[{\"id\":\"e3\"}],"
                        + "\"pagination\":{\"limit\":2,\"nextCursor\":null,\"hasMore\":false}}");
        CursorPage<Event> page = client(transport).events().list("purchases", null, null, 2);
        List<String> ids = new ArrayList<>();
        for (Event event : page) ids.add(event.id());
        assertEquals(List.of("e1", "e2", "e3"), ids);
        assertTrue(transport.requests.get(0).url().contains("schema=purchases"));
        assertTrue(transport.requests.get(1).url().contains("cursor=cur2"));
    }

    @Test
    void templatesSendReturnsResponseBody() {
        StubTransport transport = new StubTransport()
                .enqueue(200, "{\"data\":{\"emailId\":\"em1\",\"status\":\"sent\",\"error\":null}}");
        TemplateSendResponse result = client(transport)
                .templates()
                .send("tmpl_1", Map.of("contact", Map.of("email", "a@b.com")));
        assertEquals("em1", result.emailId());
        assertEquals("sent", result.status());
        assertTrue(transport.requests.get(0).body().contains("\"data\""));
    }

    @Test
    void suppressionsBatchCreateParsesResult() {
        StubTransport transport = new StubTransport()
                .enqueue(200, "{\"data\":{\"results\":[{\"index\":0,\"status\":\"created\",\"id\":\"sup1\","
                        + "\"reason\":\"manual\",\"scope\":\"space\",\"identifierHash\":\"h1\",\"affectedContactCount\":2}],"
                        + "\"summary\":{\"created\":1,\"exists\":0,\"failed\":0}}}");
        SuppressionBatchCreateResult result = client(transport)
                .suppressions()
                .batchCreate(List.of(SuppressionInput.of("a@b.com", SuppressionCreateReason.MANUAL)));
        assertEquals(1, result.summary().created());
        assertEquals("created", result.results().get(0).status());
        assertEquals(SuppressionReason.MANUAL, result.results().get(0).reason());
        assertEquals("POST", transport.requests.get(0).method());
        assertTrue(transport.requests.get(0).url().endsWith("/contacts/suppressions/batch"));
        assertTrue(transport.requests.get(0).body().contains("suppressions"));
    }

    @Test
    void importsDownloadFailureLogReturnsRawCsv() {
        StubTransport transport = new StubTransport()
                .enqueue(200, Map.of("content-type", "text/csv"), "row,error\n5,bad email\n");
        String csv = client(transport).imports().downloadFailureLog("imp1");
        assertEquals("row,error\n5,bad email\n", csv);
        assertTrue(transport.requests.get(0).url().endsWith("/imports/imp1/failure-log"));
    }

    @Test
    void topicsCreateSerializesEnumsAndParsesPrivate() {
        StubTransport transport = new StubTransport()
                .enqueue(201, "{\"data\":{\"id\":\"top1\",\"createdAt\":\"2026-01-01\",\"updatedAt\":\"2026-01-01\","
                        + "\"name\":\"News\",\"description\":null,\"color\":\"blue\",\"channel\":\"email\",\"private\":true}}");
        Topic topic = client(transport)
                .topics()
                .create(TopicCreateParams.builder("News").color(BadgeColor.BLUE).isPrivate(true).build());
        assertEquals(BadgeColor.BLUE, topic.color());
        assertEquals(CommunicationChannel.EMAIL, topic.channel());
        assertTrue(topic.isPrivate());
        assertTrue(transport.requests.get(0).body().contains("\"color\":\"blue\""));
        assertTrue(transport.requests.get(0).body().contains("\"private\":true"));
    }

    @Test
    void segmentsCountReturnsCounts() {
        StubTransport transport = new StubTransport().enqueue(200, "{\"data\":{\"count\":12,\"total\":100}}");
        SegmentCount count = client(transport).segments().count("seg1");
        assertEquals(12, count.count());
        assertEquals(100, count.total());
        assertTrue(transport.requests.get(0).url().endsWith("/segments/seg1/count"));
    }
}
