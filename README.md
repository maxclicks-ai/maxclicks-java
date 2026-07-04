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
    implementation 'ai.maxclicks:maxclicks-java:1.0.0'
}
```

Maven:

```xml
<dependency>
  <groupId>ai.maxclicks</groupId>
  <artifactId>maxclicks-java</artifactId>
  <version>1.0.0</version>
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

## Resource surface (28 operations)

```java
mc.me();                                                  // GET /me

mc.schemas().list(types, limit, offset);                  // GET /schemas
mc.schemas().get(schema);                                 // GET /schemas/{schema}

mc.attributes().list(schema, limit, offset);              // GET /schemas/{schema}/attributes
mc.attributes().get(schema, attribute);                   // GET .../attributes/{attribute}

mc.records().create(schema, input);                       // POST .../records
mc.records().upsert(schema, input);                       // POST .../records/upsert
mc.records().list(schema, limit, offset);                 // GET  .../records
mc.records().get(schema, id);                             // GET  .../records/{id}
mc.records().update(schema, id, input);                   // PATCH .../records/{id}
mc.records().delete(schema, id);                          // DELETE .../records/{id}
mc.records().auditTrail(schema, id, channel, limit, off); // GET  .../records/{id}/audit-trail

mc.suppressions().create(SuppressionInput.of(...));       // POST /contacts/suppressions
mc.suppressions().delete(id);                             // DELETE /contacts/suppressions/{id}

mc.events().fire(schema, input);                          // POST /events/{schema}
mc.events().fireBatch(schema, events, onError);           // POST /events/{schema}/batch
mc.events().get(id);                                      // GET  /events/{id}

mc.templates().send(templateId, data);                    // POST /templates/{id}/send

mc.webhooks().create(WebhookCreateParams.builder(...));   // POST /webhooks
mc.webhooks().list(limit, offset);                        // GET  /webhooks
mc.webhooks().get(id);                                    // GET  /webhooks/{id}
mc.webhooks().update(id, WebhookUpdateParams.builder());  // PATCH /webhooks/{id}
mc.webhooks().delete(id);                                 // DELETE /webhooks/{id}
mc.webhooks().rotateSecret(id);                           // POST /webhooks/{id}/rotate-secret

mc.workflows().trigger(reference, body);                  // POST /workflows/{reference}

mc.forms().submit(formId, FormSubmission.builder(...));   // POST /forms/{id}/submit          (no auth)
mc.forms().confirmDoubleOptIn(formId, token);             // GET  /forms/{id}/confirm/{token} (no auth)

mc.emails().unsubscribeOneClick(emailId);                 // POST /emails/{id}/unsubscribe    (no auth)
```

### Notes on a few endpoints

- **Records and events** are flat objects that carry arbitrary custom attribute keys.
  `MaxclicksRecord` / `Event` preserve every field: use `id()`, `email()`, etc. for known
  fields and `get(key)` / `getString(key)` / `fields()` for custom ones. Inputs are plain
  `Map<String, ?>`; an explicit `null` value clears a nullable field.
- **`events().fireBatch`** treats a `422` response as a normal business result (it is parsed
  into `BatchFireResult`, not thrown).
- **`templates().send`** and **`workflows().trigger`** return no body; any warnings arrive
  via the `onWarning` callback. `workflows().trigger` maps a `text/plain` error body onto the
  usual typed error.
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
