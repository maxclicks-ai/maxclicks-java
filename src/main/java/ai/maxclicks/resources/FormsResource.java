package ai.maxclicks.resources;

import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import ai.maxclicks.models.FormSubmission;
import ai.maxclicks.models.FormSubmissionResult;
import ai.maxclicks.models.RedirectResult;

/** Submit public forms and confirm double opt-ins. These endpoints are unauthenticated. */
public final class FormsResource {

    private final RestClient http;

    public FormsResource(RestClient http) {
        this.http = http;
    }

    /** Submits a public form. Returns the created contact id, or a pending double opt-in status. */
    public FormSubmissionResult submit(String formId, FormSubmission submission) {
        return http.request(
                RequestSpec.of("POST", "/forms/" + Uris.encodePathSegment(formId) + "/submit")
                        .body(submission.toBody())
                        .auth(false)
                        .build(),
                FormSubmissionResult.class);
    }

    /** Redeems a double opt-in confirmation token, following the redirect to its landing page. */
    public RedirectResult confirmDoubleOptIn(String formId, String token) {
        String path = "/forms/" + Uris.encodePathSegment(formId) + "/confirm/" + Uris.encodePathSegment(token);
        RestClient.RedirectOutcome outcome = http.requestRedirect(
                RequestSpec.of("GET", path).auth(false).acceptStatuses(301, 302, 303, 307, 308).build());
        return new RedirectResult(outcome.status(), outcome.redirectUrl());
    }
}
