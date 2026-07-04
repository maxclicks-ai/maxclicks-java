package ai.maxclicks.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The default {@link Transport}, backed by {@link java.net.http.HttpClient}. */
public final class JdkTransport implements Transport {

    private final HttpClient client;

    public JdkTransport() {
        this(HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(30))
                .build());
    }

    public JdkTransport(HttpClient client) {
        this.client = client;
    }

    @Override
    public TransportResponse send(TransportRequest request) throws IOException, InterruptedException {
        HttpRequest.BodyPublisher publisher = request.body() == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(request.body());

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(request.url()))
                .timeout(request.timeout())
                .method(request.method(), publisher);

        for (Map.Entry<String, String> header : request.headers().entrySet()) {
            builder.header(header.getKey(), header.getValue());
        }

        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        Map<String, String> headers = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : response.headers().map().entrySet()) {
            List<String> values = entry.getValue();
            if (!values.isEmpty()) headers.put(entry.getKey().toLowerCase(), values.get(0));
        }

        return new TransportResponse(
                response.statusCode(), headers, response.body() == null ? "" : response.body(), response.uri().toString());
    }
}
