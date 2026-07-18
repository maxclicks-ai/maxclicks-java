package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.ApiKey;
import ai.maxclicks.models.ApiKeyCreateParams;
import ai.maxclicks.models.ApiKeyWithSecret;
import ai.maxclicks.models.Deleted;

/** Manage API keys. Requires an admin key. */
public final class ApiKeysResource {

    private final RestClient http;

    public ApiKeysResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's API keys. Paginated. */
    public Page<ApiKey> list() {
        return list(null, null);
    }

    /** Lists the space's API keys with paging. */
    public Page<ApiKey> list(Integer limit, Integer offset) {
        PageFetcher<ApiKey> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/api-keys").query("limit", pageLimit).query("offset", pageOffset).build(),
                ApiKey.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Creates an API key. The response includes the plaintext key, shown only here. */
    public ApiKeyWithSecret create(ApiKeyCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/api-keys").body(params.toBody()).build(), ApiKeyWithSecret.class);
    }

    /** Permanently deletes an API key. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/api-keys/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }
}
