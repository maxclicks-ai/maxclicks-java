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

Retries use exponential backoff with full jitter (base ~500ms, cap ~8s), up to `maxRetries`
extra attempts. A `Retry-After` header (delay seconds or HTTP date) is used as the delay floor.

What gets retried depends on whether replaying the request could duplicate a side effect:

| Failure                        | Read (`GET`) | Write with an idempotency key | Write without one |
| ------------------------------ | ------------ | ----------------------------- | ----------------- |
| Transport error / timeout      | retried      | retried                       | **not retried**   |
| `5xx`                          | retried      | retried                       | **not retried**   |
| `429`                          | retried      | retried                       | retried           |

A keyless write is never replayed after a timeout or a `5xx`, because neither outcome proves
the server did not already apply it: replaying a `templates().send` could deliver the same
email twice, and replaying a `records().create` could create a duplicate. A `429` is different
and is always retried: the server answered, and that answer says the rate limiter rejected the
request before it was applied.

To get retries back on a write, pass an idempotency key (below).

Rate limits (documented, enforced server-side): 100 req/s reads, 25 req/s writes per key.

## Idempotency

The write operations the API documents as idempotency-aware take a client-generated key as a
trailing argument. It is sent as the `Idempotency-Key` header; the server replays the first
result instead of executing the call twice, which also makes the SDK willing to retry it.

```java
String key = java.util.UUID.randomUUID().toString();

MaxclicksRecord contact = mc.records().upsert("students",
        Map.of("email", "ada@example.com"),
        key);
```

Generate a **fresh key per logical operation** and reuse it only when retrying that same
operation. A key shared across unrelated calls makes the server treat them as replays of each
other.

Seven operations accept a key; no other method does:

| Method                              | Endpoint                                  |
| ----------------------------------- | ----------------------------------------- |
| `records().create`                  | `POST /schemas/{schema}/records`          |
| `records().upsert`                  | `POST /schemas/{schema}/records/upsert`   |
| `suppressions().batchCreate`        | `POST /contacts/suppressions/batch`       |
| `suppressions().batchRemove`        | `POST /contacts/suppressions/batch-remove`|
| `broadcasts().send`                 | `POST /broadcasts/{id}/send`              |
| `templates().send`                  | `POST /templates/{id}/send`               |
| `workflows().trigger`               | `POST /workflows/{reference}`             |

Each is an overload of the existing method, so calls that omit the key keep working unchanged
and send no header.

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

The client mirrors the v1 API. Management resources return typed models and take
builder-style params; contact/object/event _data_ is passed and returned as flat maps.

```java
mc.me();                                                    // GET /me

// Schemas
mc.schemas().list(types, limit, offset);                    // GET  /schemas
mc.schemas().get(schema);                                   // GET  /schemas/{schema}

// Attributes
mc.attributes().list(schema, limit, offset);                // GET  /schemas/{schema}/attributes

// Records (contact + object schemas)
mc.records().create(schema, input[, idempotencyKey]);       // POST .../records
mc.records().upsert(schema, input[, idempotencyKey]);       // POST .../records/upsert
mc.records().list(schema, limit, offset);                   // GET  .../records
mc.records().get(schema, id);                               // GET  .../records/{id}
mc.records().update(schema, id, input);                     // PATCH .../records/{id}
mc.records().delete(schema, id);                            // DELETE .../records/{id}
mc.records().auditTrail(schema, id, channel, limit, off);   // GET  .../records/{id}/audit-trail

// Suppressions (admin key)
mc.suppressions().list(identifier, limit, offset);          // GET  /contacts/suppressions
mc.suppressions().create(SuppressionInput.of(email, SuppressionCreateReason.MANUAL));
mc.suppressions().batchCreate(inputs[, idempotencyKey]);    // POST /contacts/suppressions/batch
mc.suppressions().batchRemove(ids[, idempotencyKey]);       // POST /contacts/suppressions/batch-remove
mc.suppressions().delete(id);                               // DELETE /contacts/suppressions/{id}

// Events
mc.events().fire(schema, input);                            // POST /events/{schema}
mc.events().fireBatch(schema, events, onError);             // POST /events/{schema}/batch
mc.events().list(schema, from, to, limit);                  // GET  /events            (cursor page)

// Domains
mc.domains().list(limit, offset);                           // GET  /domains
mc.domains().get(id);                                       // GET  /domains/{id}

// Senders
mc.senders().list(limit, offset);                           // GET  /senders

// Topics
mc.topics().list(limit, offset);                            // GET  /topics
mc.topics().get(id);                                        // GET  /topics/{id}

// Segments (AI-generated contact filters)
mc.segments().list(limit, offset);                          // GET  /segments
mc.segments().create(SegmentCreateParams.builder(name, contactSchema, requirements).build());
mc.segments().get(id);                                      // GET  /segments/{id}
mc.segments().delete(id);                                   // DELETE /segments/{id}
mc.segments().count(id);                                    // GET  /segments/{id}/count
mc.segments().contacts(id, limit, offset);                  // GET  /segments/{id}/contacts

// Broadcasts
mc.broadcasts().list(limit, offset);                        // GET  /broadcasts
mc.broadcasts().get(id);                                    // GET  /broadcasts/{id}
mc.broadcasts().update(id, BroadcastUpdateParams.builder().name("...").build());
mc.broadcasts().send(id, scheduledFor[, idempotencyKey]);   // POST /broadcasts/{id}/send
mc.broadcasts().runs(id, limit, offset);                    // GET  /broadcasts/{id}/runs
mc.broadcasts().metrics(id);                                // GET  /broadcasts/{id}/metrics

// Templates
mc.templates().list(limit, offset);                         // GET  /templates
mc.templates().get(id);                                     // GET  /templates/{id}
mc.templates().send(templateId, data[, idempotencyKey]);    // POST /templates/{id}/send

// Webhooks
mc.webhooks().create(WebhookCreateParams.builder(url, trigger).build());
mc.webhooks().list(limit, offset);                          // GET  /webhooks
mc.webhooks().get(id);                                      // GET  /webhooks/{id}
mc.webhooks().update(id, WebhookUpdateParams.builder().build());
mc.webhooks().delete(id);                                   // DELETE /webhooks/{id}
mc.webhooks().rotateSecret(id);                             // POST /webhooks/{id}/rotate-secret

// Workflows
mc.workflows().trigger(reference, body[, idempotencyKey]);  // POST /workflows/{reference}
mc.workflows().list(limit, offset);                         // GET  /workflows
mc.workflows().get(id);                                     // GET  /workflows/{id}
mc.workflows().pause(id);                                   // POST /workflows/{id}/pause
mc.workflows().unpause(id);                                 // POST /workflows/{id}/unpause
mc.workflows().runs(id, limit, offset);                     // GET  /workflows/{id}/runs
mc.workflows().getRun(id, runId);                           // GET  /workflows/{id}/runs/{runId}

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

Publishing to Maven Central (namespace verification, GPG key, Central token, and the
release steps) is documented in [RELEASING.md](./RELEASING.md).

## License

MIT. See [LICENSE](./LICENSE).
