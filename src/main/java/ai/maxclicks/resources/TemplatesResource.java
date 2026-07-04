package ai.maxclicks.resources;

import ai.maxclicks.http.RequestSpec;
import ai.maxclicks.http.RestClient;
import ai.maxclicks.http.Uris;
import java.util.Map;

/** Send stored message templates. */
public final class TemplatesResource {

    private final RestClient http;

    public TemplatesResource(RestClient http) {
        this.http = http;
    }

    /**
     * Sends a template to the recipient resolved from {@code data}. Renders and
     * dispatches synchronously; the response body is empty. Any warnings are
     * delivered through the configured {@code onWarning} callback.
     *
     * @param data payload keyed by the template's expected data-representation properties
     */
    public void send(String templateId, Map<String, ?> data) {
        http.requestVoid(RequestSpec.of("POST", "/templates/" + Uris.encodePathSegment(templateId) + "/send")
                .body(Map.of("data", data))
                .build());
    }
}
