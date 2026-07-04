package ai.maxclicks.resources;

import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.Deleted;
import ai.maxclicks.models.Suppression;
import ai.maxclicks.models.SuppressionInput;

/** Manage the space's email suppression (do-not-contact) list. Requires an admin key. */
public final class SuppressionsResource {

    private final RestClient http;

    public SuppressionsResource(RestClient http) {
        this.http = http;
    }

    /** Suppresses an email identifier for the space. */
    public Suppression create(SuppressionInput input) {
        return http.request(
                RequestSpec.of("POST", "/contacts/suppressions").body(input.toBody()).build(), Suppression.class);
    }

    /** Removes a suppression by id, re-allowing communication to that identifier. */
    public Deleted delete(String id) {
        return http.request(
                RequestSpec.of("DELETE", "/contacts/suppressions/" + Uris.encodePathSegment(id)).build(),
                Deleted.class);
    }
}
