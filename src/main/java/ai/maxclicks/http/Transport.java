package ai.maxclicks.http;

import java.io.IOException;

/**
 * The pluggable HTTP layer. The default implementation wraps
 * {@link java.net.http.HttpClient}; tests and custom runtimes can supply their own.
 */
public interface Transport {

    /**
     * Sends one request and returns the response. Redirects must be followed, and
     * the final URL reported on the response.
     *
     * @throws IOException          on any transport failure (connection reset, DNS, timeout)
     * @throws InterruptedException if the calling thread is interrupted
     */
    TransportResponse send(TransportRequest request) throws IOException, InterruptedException;
}
