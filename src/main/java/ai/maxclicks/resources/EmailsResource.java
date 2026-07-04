package ai.maxclicks.resources;

import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.RedirectResult;
import java.util.Map;

/** Email recipient actions. These endpoints are unauthenticated. */
public final class EmailsResource {

    private final RestClient http;

    public EmailsResource(RestClient http) {
        this.http = http;
    }

    /** Performs an RFC 8058 one-click unsubscribe for a sent email, following the redirect. */
    public RedirectResult unsubscribeOneClick(String emailId) {
        RestClient.RedirectOutcome outcome = http.requestRedirect(
                RequestSpec.of("POST", "/emails/" + Uris.encodePathSegment(emailId) + "/unsubscribe")
                        .formBody(Map.of("List-Unsubscribe", "One-Click"))
                        .auth(false)
                        .acceptStatuses(301, 302, 303, 307, 308)
                        .build());
        return new RedirectResult(outcome.status(), outcome.redirectUrl());
    }
}
