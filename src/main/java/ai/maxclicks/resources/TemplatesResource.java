package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Template;
import ai.maxclicks.models.TemplateSendResponse;
import java.util.Map;

/** Read and send stored message templates. */
public final class TemplatesResource {

    private final RestClient http;

    public TemplatesResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's templates. Paginated. */
    public Page<Template> list() {
        return list(null, null);
    }

    /** Lists the space's templates with paging. */
    public Page<Template> list(Integer limit, Integer offset) {
        PageFetcher<Template> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/templates")
                        .query("limit", pageLimit)
                        .query("offset", pageOffset)
                        .build(),
                Template.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a template by id. */
    public Template get(String id) {
        return http.request(
                RequestSpec.of("GET", "/templates/" + Uris.encodePathSegment(id)).build(), Template.class);
    }

    /**
     * Renders and sends a template to the recipient resolved from {@code data}. The send
     * is synchronous. A genuine SES send failure returns a response with {@code status}
     * {@code "failed"} and a generic {@code error} rather than throwing; pre-send
     * validation and eligibility failures throw as request errors. Any warnings are
     * delivered through the configured {@code onWarning} callback.
     *
     * @param data payload keyed by the template's expected data-representation properties
     */
    public TemplateSendResponse send(String templateId, Map<String, ?> data) {
        return send(templateId, data, null);
    }

    /**
     * Renders and sends a template, sending {@code idempotencyKey} as the
     * {@code Idempotency-Key} header. Supply one whenever a duplicate email would be
     * worse than a failed one: it is also what makes the SDK retry the send after a
     * timeout instead of giving up.
     *
     * @param idempotencyKey a client-generated key, or {@code null} for none
     */
    public TemplateSendResponse send(String templateId, Map<String, ?> data, String idempotencyKey) {
        return http.request(
                RequestSpec.of("POST", "/templates/" + Uris.encodePathSegment(templateId) + "/send")
                        .body(Map.of("data", data))
                        .idempotencyKey(idempotencyKey)
                        .build(),
                TemplateSendResponse.class);
    }
}
