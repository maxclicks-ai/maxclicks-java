package ai.maxclicks.resources;

import ai.maxclicks.Page;
import ai.maxclicks.PageFetcher;
import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.Domain;
import ai.maxclicks.models.DomainCreateParams;

/** Manage sending domains and their DNS verification. */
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

    /** Adds a domain, provisioning its AWS SES resources and returning the DNS records to add. */
    public Domain create(DomainCreateParams params) {
        return http.request(
                RequestSpec.of("POST", "/domains").body(params.toBody()).build(), Domain.class);
    }

    /** Fetches a domain by id, including its live-checked DNS records. */
    public Domain get(String id) {
        return http.request(
                RequestSpec.of("GET", "/domains/" + Uris.encodePathSegment(id)).build(), Domain.class);
    }

    /** Permanently deletes a domain and tears down its AWS SES resources. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/domains/" + Uris.encodePathSegment(id)).build(), Deleted.class);
    }

    /** Live-checks AWS SES and DNS, syncs the verification state, and returns the refreshed domain. */
    public Domain verify(String id) {
        return http.request(
                RequestSpec.of("POST", "/domains/" + Uris.encodePathSegment(id) + "/verify").build(), Domain.class);
    }
}
