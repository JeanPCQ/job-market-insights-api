//Package: Which folder this file lives in. Same folder as RemoteOkJob
//So this class can use RemoteOkJob without importing it
package io.github.jeanpcq.job_aggregator_api.source.remoteok;

//IMPORTS tools from other libraries this file uses
import java.util.List; //Java's ordered collection; we return a list of jobs
import org.springframework.core.ParameterizedTypeReference; // tells Jackson the full type: List<RemoteOkJob>
import org.springframework.http.HttpHeaders; //constants for standard header names (USER_AGENT..)
import org.springframework.web.bind.annotation.GetMapping; // connects a GET URL to a method
import org.springframework.web.bind.annotation.RequestMapping; // Sets a URL prefix for every method in the class
import org.springframework.web.bind.annotation.RestController; // marks this class as a web endpoint
import org.springframework.web.client.RestClient; //Springs HTTP client, the thing that calls other APIs

// @RestController tells Spring two things:
//   1. "This class handles web requests," so Spring creates it automatically at startup.
//      Spring finds it because it's inside your main package (component scanning).
//   2. "Convert whatever the methods return into JSON," so our List<RemoteOkJob> becomes JSON automatically.
@RestController

// Every URL in this class starts with /raw
// ("raw" = we're showing RemoteOK's data as-is, before any cleaning)
@RequestMapping("/raw")

// A CLASS, not a record: it DOES work (handles requests, calls an API). That's test #1.
// The class name must exactly match the file name: RemoteOkController.java
public class RemoteOkController {

    // FIELD: the HTTP client we use to call RemoteOK.
    //   private = only this class can touch it
    //   final   = assigned once (in the constructor) and never replaced
    private final RestClient restClient;

    // CONSTRUCTOR: runs once, when Spring creates this controller at startup.
    // Same name as the class and no return type; that's what makes it a constructor.
    //
    // We ask for a RestClient.Builder in the parameters, and Spring provides one.
    // This is CONSTRUCTOR INJECTION: declare what you need, and Spring hands it to you.
    // (We use Spring's pre-configured builder, not RestClient.create(), so tracing
    //  and timeouts can be added later without changing this code.)
    public RemoteOkController(RestClient.Builder builder) {
        this.restClient = builder                          // start from Spring's builder...
                .baseUrl("https://remoteok.com")           // ...every request goes to this address
                .defaultHeader(HttpHeaders.USER_AGENT,     // ...identify ourselves on every request;
                        "job-aggregator-api (learning project)") // many APIs block anonymous callers
                .build();                                  // ...finish configuring -> a ready RestClient
    }

    // @GetMapping: when a browser requests GET /raw/remoteok, Spring runs this method.
    // Full URL = /raw (class) + /remoteok (method) = http://localhost:8080/raw/remoteok
    @GetMapping("/remoteok")

    // public                -> Spring can call it
    // List<RemoteOkJob>     -> it returns a list of objects shaped by your record
    // remoteOk()            -> method name (camelCase, starts lowercase)
    public List<RemoteOkJob> remoteOk() {

        // ⭐ THE API CALL ⭐
        return restClient.get()      // 1. build a GET request (GET = "give me data")
                .uri("/api")         // 2. path added to baseUrl -> https://remoteok.com/api
                .retrieve()          // 3. send the request and receive the response
                                     //    (throws an error automatically on 4xx/5xx responses)
                .body(new ParameterizedTypeReference<List<RemoteOkJob>>() {});
                                     // 4. convert the JSON body into List<RemoteOkJob>,
                                     //    using your record as the template for each job.
                                     //
                                     //    Why the long wrapper? Java "forgets" generic types at runtime,
                                     //    so List<RemoteOkJob>.class doesn't exist. This wrapper keeps the
                                     //    full type so Jackson knows to build RemoteOkJob objects,
                                     //    not just generic maps.
    }
}
