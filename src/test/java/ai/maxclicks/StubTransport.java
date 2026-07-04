package ai.maxclicks;

import ai.maxclicks.http.Transport;
import ai.maxclicks.http.TransportRequest;
import ai.maxclicks.http.TransportResponse;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/** A queue-driven {@link Transport} for tests: no real network. */
final class StubTransport implements Transport {

    /** A canned outcome: either a response or a thrown transport error. */
    sealed interface Outcome permits Response, Failure {}

    record Response(int status, Map<String, String> headers, String body) implements Outcome {}

    record Failure(IOException error) implements Outcome {}

    private final Deque<Outcome> outcomes = new ArrayDeque<>();
    final List<TransportRequest> requests = new ArrayList<>();

    StubTransport enqueue(int status, String body) {
        return enqueue(status, Map.of("content-type", "application/json"), body);
    }

    StubTransport enqueue(int status, Map<String, String> headers, String body) {
        outcomes.add(new Response(status, headers, body));
        return this;
    }

    StubTransport enqueueFailure(IOException error) {
        outcomes.add(new Failure(error));
        return this;
    }

    @Override
    public TransportResponse send(TransportRequest request) throws IOException {
        requests.add(request);
        Outcome outcome = outcomes.poll();
        if (outcome == null) throw new IllegalStateException("No stubbed response for " + request.method() + " " + request.url());
        if (outcome instanceof Failure failure) throw failure.error();
        Response response = (Response) outcome;
        return new TransportResponse(response.status(), response.headers(), response.body(), request.url());
    }
}
