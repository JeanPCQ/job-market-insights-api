//Package: The Folder this file lives in
package io.github.jeanpcq.job_aggregator_api.source.remoteok;

// IMPORTS: tools from other libraries this file uses.
import java.util.List;                                       // Java's ordered collection; we return a List of jobs
import org.springframework.core.ParameterizedTypeReference;  // tells Jackson the full type: List<RemoteOkJob>
import org.springframework.http.HttpHeaders;                 // standard header names, like USER_AGENT
import org.springframework.stereotype.Component;             // marks this class so Spring creates and manages it
import org.springframework.web.client.RestClient;            // Spring's HTTP tool for calling other APIs

// @Component: "Spring, create one of these at startup."
// That's what lets the controller ask for a RemoteOkClient in its constructor.
@Component

// CLIENT LAYER: its only job is to talk to RemoteOK and hand back clean data.
// A CLASS, not a record, because it DOES work.
public class RemoteOkClient {

    // FIELD: the HTTP tool, configured for RemoteOK.
    //   private = only this class can use it
    //   final   = set once in the constructor, never replaced
    private final RestClient restClient;

    // CONSTRUCTOR: runs once at startup. Spring hands us its pre-configured builder.
    // (Using Spring's builder, not RestClient.create(), keeps tracing and timeouts working later.)
    public RemoteOkClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://remoteok.com")                 // every request starts with this address
                .defaultHeader(HttpHeaders.USER_AGENT,           // identify ourselves;
                        "job-aggregator-api (learning project)") // many APIs block anonymous callers
                .build();                                        // finish setup → ready to use
    }

    // PUBLIC METHOD: the controller calls this to get RemoteOK's jobs.
    public List<RemoteOkJob> fetchJobs() {

        // 1. CALL THE API and turn the JSON into a list of RemoteOkJob objects.
        List<RemoteOkJob> jobs = restClient.get()   // build a GET request
                .uri("/api")                        // → https://remoteok.com/api
                .retrieve()                         // send it, receive the response
                .body(new ParameterizedTypeReference<List<RemoteOkJob>>() {}); // JSON → List<RemoteOkJob>

        // 2. SAFETY CHECK: if nothing came back, return an empty list instead of crashing.
        if (jobs == null) {
            return List.of();
        }

        // 3. CLEAN RemoteOK's quirk: the first item is a legal notice, not a job.
        //    Real jobs always have an id; the notice doesn't. So keep only items with an id.
        return jobs.stream()                        // go through each item
                .filter(job -> job.id() != null)    // keep it only if it has an id
                .toList();                          // collect the real jobs into a new list
    }
}
