package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Domain;

/** Read access to the space's sending domains and their DNS verification state. */
public final class DomainsResource {

    private final RestClient http;

    public DomainsResource(RestClient http) {
        this.http = http;
    }

    /** Lists the space's domains, without their DNS records. Paginated. */
    public Page<Domain> list() {
        return list(null, null);
    }

    /** Lists the space's domains with paging. Items omit DNS records; call {@link #get(String)} for them. */
    public Page<Domain> list(Integer limit, Integer offset) {
        PageFetcher<Domain> fetcher = (pageLimit, pageOffset) -> http.requestPage(
                RequestSpec.of("GET", "/domains").query("limit", pageLimit).query("offset", pageOffset).build(),
                Domain.class);
        return Page.first(fetcher, limit, offset);
    }

    /** Fetches a domain by id, including its live-checked DNS records. */
    public Domain get(String id) {
        return http.request(
                RequestSpec.of("GET", "/domains/" + Uris.encodePathSegment(id)).build(), Domain.class);
    }
}
