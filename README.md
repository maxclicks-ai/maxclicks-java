# maxclicks Java SDK

The official Java SDK for the [maxclicks](https://maxclicks.ai) Public API v1. Idiomatic
Java 17, one small dependency (Jackson), a builder-configured client, immutable models,
lazy auto-pagination, a full typed error hierarchy, and reliable retries with jittered
backoff and `Retry-After` support.

- **Group / artifact:** `ai.maxclicks:maxclicks-java`
- **Java package:** `ai.maxclicks`
- **Requires:** Java 17+

## Installation

Gradle:

```groovy
dependencies {
    implementation 'ai.maxclicks:maxclicks-java:1.1.0'
}
```

Maven:

```xml
<dependency>
  <groupId>ai.maxclicks</groupId>
  <artifactId>maxclicks-java</artifactId>
  <version>1.1.0</version>
</dependency>
```

## Quickstart

```java
import ai.maxclicks.Maxclicks;
import ai.maxclicks.models.Me;
import ai.maxclicks.models.MaxclicksRecord;
import java.util.Map;

Maxclicks mc = Maxclicks.builder()
        .apiKey("sk_live_...")   // or set MAXCLICKS_API_KEY and call .build() with no apiKey
        .build();

Me me = mc.me();
System.out.println(me.space().slug());

// Records are flat maps with any custom attribute keys.
MaxclicksRecord contact = mc.records().upsert("students", Map.of(
        "email", "ada@example.com",
        "firstName", "Ada",
        "loyaltyTier", "gold"));   // a custom attribute
System.out.println(contact.id() + " " + contact.getString("loyaltyTier"));
```

## Configuration

Build the client with `Maxclicks.builder()`:

| Option           | Default                          | Description                                            |
| ---------------- | -------------------------------- | ------------------------------------------------------ |
| `apiKey`         | `MAXCLICKS_API_KEY` env fallback | Bearer API key.                                        |
| `baseUrl`        | `https://api.maxclicks.ai/v1`    | Override for staging (`Maxclicks.STAGE_BASE_URL`).     |
| `timeout`        | 60s                              | Per-request timeout (`Duration`).                      |
| `maxRetries`     | 2                                | Additional attempts on retryable failures.             |
| `transport`      | JDK `HttpClient`                 | Injectable `Transport` for testing / custom runtimes.  |
| `defaultHeader`  | –                                | Extra header merged into every request.                |
| `onWarning`      | –                                | Callback for API warnings.                             |

```java
Maxclicks mc = Maxclicks.builder()
        .apiKey(System.getenv("MAXCLICKS_API_KEY"))
        .baseUrl(Maxclicks.STAGE_BASE_URL)
        .timeout(java.time.Duration.ofSeconds(30))
        .maxRetries(4)
        .onWarning((warnings, ctx) -> System.err.println(ctx.path() + ": " + warnings))
        .build();
```

Every request carries `Authorization: Bearer <apiKey>`, `Accept: application/json`, and
`X-Maxclicks-Client: maxclicks-java/<version>`. The public form and email endpoints
(`forms().submit`, `forms().confirmDoubleOptIn`, `emails().unsubscribeOneClick`) send no
auth header.

## Error handling

Every failure throws an unchecked subclass of `MaxclicksException`. Each API error carries
`status()`, `code()`, `type()`, `headers()`, and `raw()`.

```java
import ai.maxclicks.errors.*;

try {
    mc.schemas().get("does-not-exist");
} catch (MaxclicksNotFoundException e) {
    System.out.println(e.statusCode() + " " + e.code() + " " + e.getMessage());
} catch (MaxclicksRateLimitException e) {
    System.out.println("retry after ms: " + e.retryAfterMs());
} catch (MaxclicksApiException e) {
    // any other 4xx/5xx
} catch (MaxclicksException e) {
    // configuration / connection / timeout errors
}
```

| Exception                             | When                                             |
| ------------------------------------- | ------------------------------------------------ |
| `MaxclicksBadRequestException`        | 400                                              |
| `MaxclicksAuthenticationException`    | 401                                              |
| `MaxclicksPermissionException`        | 403                                              |
| `MaxclicksNotFoundException`          | 404                                              |
| `MaxclicksConflictException`          | 409                                              |
| `MaxclicksUnprocessableEntityException` | 422                                            |
| `MaxclicksRateLimitException`         | 429 (carries `retryAfterMs()`)                   |
| `MaxclicksServerException`            | 5xx                                              |
| `MaxclicksConnectionException`        | transport failure (DNS/TCP/TLS)                  |
| `MaxclicksTimeoutException`           | request exceeded the timeout                     |
| `MaxclicksConfigurationException`     | programmer error (e.g. missing API key)          |

### Retries

`429`, `5xx`, and transport/timeout errors are retried up to `maxRetries` times with
exponential backoff and full jitter (base ~500ms, cap ~8s). A `Retry-After` header (delay
seconds or HTTP date) is used as the delay floor.

Rate limits (documented, enforced server-side): 100 req/s reads, 25 req/s writes per key.

## Pagination

List methods return a `Page<T>` that is `Iterable<T>` and auto-fetches subsequent pages as
you iterate (stopping when `hasMore` is false or the offset would exceed 10,000):

```java
import ai.maxclicks.Page;
import ai.maxclicks.models.MaxclicksRecord;

Page<MaxclicksRecord> page = mc.records().list("students");

page.data();          // just this page
page.pagination();    // limit / offset / totalCount / hasMore

for (MaxclicksRecord r : mc.records().list("students")) {   // every record, all pages
    System.out.println(r.email());
}

var all = mc.records().list("students").all();      // materialize everything
var emails = mc.records().list("students").stream()  // lazy stream over all pages
        .map(MaxclicksRecord::email)
        .toList();
```

`limit` (1..200, default 50) and `offset` (0..10000, default 0) are accepted on every list
method as trailing arguments.

### Cursor pagination

`events().list(...)` reads from the event archive, which is cursor-paginated rather than
offset-based. It returns a `CursorPage<Event>` with the same iteration ergonomics (`data()`,
`iterator()`, `all()`, `stream()`), driven by an opaque `nextCursor` instead of an offset:

```java
import ai.maxclicks.CursorPage;
import ai.maxclicks.models.Event;

CursorPage<Event> events = mc.events().list("purchases");        // default 7-day window
for (Event e : events) System.out.println(e.eventId());          // every event, all cursor pages

// Bounded window and page size:
mc.events().list("purchases", "2026-01-01T00:00:00Z", "2026-02-01T00:00:00Z", 200);
```

## Resource surface

The client mirrors the full v1 API. Management resources return typed models and take
builder-style params; contact/object/event _data_ is passed and returned as flat maps.

```java
mc.me();                                                    // GET /me

// Schemas
mc.schemas().list(types, limit, offset);                    // GET  /schemas
mc.schemas().get(schema);                                   // GET  /schemas/{schema}
mc.schemas().create(SchemaCreateParams.builder(type, name, namePlural, slug).build());
mc.schemas().update(schema, SchemaUpdateParams.builder().name("...").build());
mc.schemas().delete(schema);                                // DELETE /schemas/{schema}

// Attributes
mc.attributes().list(schema, limit, offset);                // GET  /schemas/{schema}/attributes
mc.attributes().get(schema, attribute);                     // GET  .../attributes/{attribute}
mc.attributes().create(schema, AttributeCreateParams.stored(key, label, definition).build());
mc.attributes().create(schema, AttributeCreateParams.evaluated(key, label, requirements).build());

// Records (contact + object schemas)
mc.records().create(schema, input);                         // POST .../records
mc.records().upsert(schema, input);                         // POST .../records/upsert
mc.records().list(schema, limit, offset);                   // GET  .../records
mc.records().get(schema, id);                               // GET  .../records/{id}
mc.records().update(schema, id, input);                     // PATCH .../records/{id}
mc.records().delete(schema, id);                            // DELETE .../records/{id}
mc.records().auditTrail(schema, id, channel, limit, off);   // GET  .../records/{id}/audit-trail

// Imports (from an already-uploaded CSV URL)
mc.imports().list(schema, limit, offset);                   // GET  /schemas/{schema}/imports
mc.imports().create(schema, ImportCreateParams.builder(fileUrl, byteSize).build());
mc.imports().get(id);                                       // GET  /imports/{id}
mc.imports().downloadFailureLog(id);                        // GET  /imports/{id}/failure-log  (raw CSV)
mc.imports().cancel(id);                                    // POST /imports/{id}/cancel

// Suppressions (admin key)
mc.suppressions().list(identifier, limit, offset);          // GET  /contacts/suppressions
mc.suppressions().get(id);                                  // GET  /contacts/suppressions/{id}
mc.suppressions().create(SuppressionInput.of(email, SuppressionCreateReason.MANUAL));
mc.suppressions().batchCreate(inputs);                      // POST /contacts/suppressions/batch
mc.suppressions().batchRemove(ids);                         // POST /contacts/suppressions/batch-remove
mc.suppressions().delete(id);                               // DELETE /contacts/suppressions/{id}

// Events
mc.events().fire(schema, input);                            // POST /events/{schema}
mc.events().fireBatch(schema, events, onError);             // POST /events/{schema}/batch
mc.events().get(id);                                        // GET  /events/{id}
mc.events().list(schema, from, to, limit);                  // GET  /events            (cursor page)

// Domains (admin key)
mc.domains().list(limit, offset);                           // GET  /domains
mc.domains().create(DomainCreateParams.builder(name).build());
mc.domains().get(id);                                       // GET  /domains/{id}
mc.domains().delete(id);                                    // DELETE /domains/{id}
mc.domains().verify(id);                                    // POST /domains/{id}/verify

// Senders
mc.senders().list(limit, offset);                           // GET  /senders
mc.senders().create(SenderCreateParams.builder(name, code, domainId).build());
mc.senders().get(id);                                       // GET  /senders/{id}
mc.senders().update(id, SenderUpdateParams.builder().name("...").build());
mc.senders().delete(id);                                    // DELETE /senders/{id}

// Topics
mc.topics().list(limit, offset);                            // GET  /topics
mc.topics().create(TopicCreateParams.builder(name).color(BadgeColor.BLUE).build());
mc.topics().get(id);                                        // GET  /topics/{id}
mc.topics().update(id, TopicUpdateParams.builder().name("...").build());
mc.topics().delete(id);                                     // DELETE /topics/{id}

// Segments (AI-generated contact filters)
mc.segments().list(limit, offset);                          // GET  /segments
mc.segments().create(SegmentCreateParams.builder(name, contactSchema, requirements).build());
mc.segments().get(id);                                      // GET  /segments/{id}
mc.segments().update(id, SegmentUpdateParams.builder().requirements("...").build());
mc.segments().delete(id);                                   // DELETE /segments/{id}
mc.segments().count(id);                                    // GET  /segments/{id}/count
mc.segments().contacts(id, limit, offset);                  // GET  /segments/{id}/contacts

// Broadcasts
mc.broadcasts().list(limit, offset);                        // GET  /broadcasts
mc.broadcasts().create(BroadcastCreateParams.builder(contactSchema).build());
mc.broadcasts().get(id);                                    // GET  /broadcasts/{id}
mc.broadcasts().update(id, BroadcastUpdateParams.builder().name("...").build());
mc.broadcasts().delete(id);                                 // DELETE /broadcasts/{id}
mc.broadcasts().send(id, scheduledFor);                     // POST /broadcasts/{id}/send
mc.broadcasts().generateAudience(id, requirements);         // POST /broadcasts/{id}/audience/generate
mc.broadcasts().runs(id, limit, offset);                    // GET  /broadcasts/{id}/runs
mc.broadcasts().metrics(id);                                // GET  /broadcasts/{id}/metrics

// Templates
mc.templates().list(limit, offset);                         // GET  /templates
mc.templates().get(id);                                     // GET  /templates/{id}
mc.templates().create(TemplateCreateParams.builder(...).build());
mc.templates().update(id, TemplateUpdateParams.builder().subject("...").build());
mc.templates().delete(id);                                  // DELETE /templates/{id}
mc.templates().duplicate(id);                               // POST /templates/{id}/duplicate
mc.templates().send(templateId, data);                      // POST /templates/{id}/send

// Webhooks
mc.webhooks().create(WebhookCreateParams.builder(url, trigger).build());
mc.webhooks().list(limit, offset);                          // GET  /webhooks
mc.webhooks().get(id);                                      // GET  /webhooks/{id}
mc.webhooks().update(id, WebhookUpdateParams.builder().build());
mc.webhooks().delete(id);                                   // DELETE /webhooks/{id}
mc.webhooks().rotateSecret(id);                             // POST /webhooks/{id}/rotate-secret

// Workflows
mc.workflows().trigger(reference, body);                    // POST /workflows/{reference}
mc.workflows().list(limit, offset);                         // GET  /workflows
mc.workflows().get(id);                                     // GET  /workflows/{id}
mc.workflows().delete(id);                                  // DELETE /workflows/{id}
mc.workflows().pause(id);                                   // POST /workflows/{id}/pause
mc.workflows().unpause(id);                                 // POST /workflows/{id}/unpause
mc.workflows().runs(id, limit, offset);                     // GET  /workflows/{id}/runs
mc.workflows().getRun(id, runId);                           // GET  /workflows/{id}/runs/{runId}

// API keys (admin key)
mc.apiKeys().list(limit, offset);                           // GET  /api-keys
mc.apiKeys().create(ApiKeyCreateParams.builder().name("ci").build());
mc.apiKeys().delete(id);                                    // DELETE /api-keys/{id}

// Public (no auth)
mc.forms().submit(formId, FormSubmission.builder(...));     // POST /forms/{id}/submit
mc.forms().confirmDoubleOptIn(formId, token);               // GET  /forms/{id}/confirm/{token}
mc.emails().unsubscribeOneClick(emailId);                   // POST /emails/{id}/unsubscribe
```

### Notes on a few endpoints

- **Records and events** are flat objects that carry arbitrary custom attribute keys.
  `MaxclicksRecord` / `Event` preserve every field: use `id()`, `email()`, etc. for known
  fields and `get(key)` / `getString(key)` / `fields()` for custom ones. Inputs are plain
  `Map<String, ?>`; an explicit `null` value clears a nullable field.
- **`events().fireBatch`** treats a `422` response as a normal business result (it is parsed
  into `BatchFireResult`, not thrown). **`events().list`** is cursor-paginated (see above).
- **`templates().send`** returns a `TemplateSendResponse` (`emailId`, `status`): a genuine send
  failure comes back with `status` `"failed"`, while pre-send validation and eligibility failures
  throw. **`workflows().trigger`** returns no body and maps a `text/plain` error onto the usual
  typed error.
- **`imports().downloadFailureLog`** returns the failure-row CSV as a raw `String`, not JSON.
- **`suppressions().create`** takes a `SuppressionCreateReason` (`MANUAL`/`LEGAL` only); reads
  can return any `SuppressionReason` (including system-applied `HARD_BOUNCE`, `SPAM_COMPLAINT`, etc.).
- **`forms().confirmDoubleOptIn`** and **`emails().unsubscribeOneClick`** follow the redirect
  and return a `RedirectResult` with the final landing URL.

## Development

```bash
gradle build     # compile, test, javadoc
gradle test      # tests only
```

Tests use an in-memory stub transport, so no network access is required.

## License

MIT. See [LICENSE](./LICENSE).
