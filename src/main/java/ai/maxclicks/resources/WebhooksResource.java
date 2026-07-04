package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.RotatedWebhookSecret;
import ai.maxclicks.models.Webhook;
import ai.maxclicks.models.WebhookCreateParams;
import ai.maxclicks.models.WebhookUpdateParams;
import ai.maxclicks.models.WebhookWithSecret;

/** Manage outgoing webhooks. */
public final class WebhooksResource {

    private final RestClient http;

    public WebhooksResource(RestClient http) {
        this.http = http;
    }

    /** Creates a webhook. The response includes the signing secret, shown only here and on rotate. */
    public WebhookWithSecret create(WebhookCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/webhooks").body(params.toBody()).build(), WebhookWithSecret.class);
    }

    /** Lists the space's webhooks, newest first. Paginated. */
    public Page<Webhook> list() {
        return list(null, null);
    }

    /** Lists the space's webhooks with paging. */
    public Page<Webhook> list(Integer limit, Integer offset) {
        PageFetcher<Webhook> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/webhooks").query("limit", pageLimit).query("offset", pageOffset).build(),
                Webhook.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a webhook by id. */
    public Webhook get(String id) {
        return http.request(
                RequestSpec.of("GET", "/webhooks/" + Uris.encodePathSegment(id)).build(), Webhook.class);
    }

    /** Updates a webhook's url, email event types, condition, and/or status. */
    public Webhook update(String id, WebhookUpdateParams params) {
        return http.request(
                RequestSpec.of("PATCH", "/webhooks/" + Uris.encodePathSegment(id)).body(params.toBody()).build(),
                Webhook.class);
    }

    /** Permanently deletes a webhook. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/webhooks/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }

    /** Rotates the webhook's signing secret and returns the new value. */
    public RotatedWebhookSecret rotateSecret(String id) {
        return http.request(
                RequestSpec.of("POST", "/webhooks/" + Uris.encodePathSegment(id) + "/rotate-secret").build(),
                RotatedWebhookSecret.class);
    }
}
