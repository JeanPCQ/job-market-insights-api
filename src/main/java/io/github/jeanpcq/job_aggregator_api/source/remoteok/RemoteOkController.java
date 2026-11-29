// PACKAGE: the folder this file lives in, under src/main/java.
// It's the same folder as RemoteOkClient and RemoteOkJob, so we can use them without importing.
package io.github.jeanpcq.job_aggregator_api.source.remoteok;

// IMPORTS: tools from other libraries that this file uses.
import java.util.List;                                          // Java's ordered collection; we return a List of jobs
import org.springframework.web.bind.annotation.GetMapping;      // connects a GET URL to a method
import org.springframework.web.bind.annotation.RequestMapping;  // sets a URL prefix for the whole class
import org.springframework.web.bind.annotation.RestController;  // marks this class as a web endpoint

// @RestController tells Spring two things:
//   1. "This class handles web requests," so Spring creates it at startup (component scanning).
//   2. "Turn whatever the methods return into JSON."
@RestController

// Every URL in this class starts with /raw
// ("raw" = RemoteOK's data in its own shape, before we normalize it)
@RequestMapping("/raw")

// A CLASS, not a record, because it DOES work: it handles requests.
// The class name must match the file name: RemoteOkController.java
public class RemoteOkController {

    // FIELD: the client that talks to RemoteOK.
    //   private = only this class can use it
    //   final   = set once in the constructor, never replaced
    // The controller holds no RestClient and no filter. That's the client's job now.
    private final RemoteOkClient remoteOkClient;

    // CONSTRUCTOR: runs once, when Spring creates this controller at startup.
    // Same name as the class, no return type.
    // CONSTRUCTOR INJECTION: we ask for a RemoteOkClient, and Spring hands us the one it created
    // (it can do that because RemoteOkClient is marked @Component).
    public RemoteOkController(RemoteOkClient remoteOkClient) {
        this.remoteOkClient = remoteOkClient;   // keep it in our field for later use
    }

    // @GetMapping: when a browser requests GET /raw/remoteok, Spring runs this method.
    // Full URL = /raw (class) + /remoteok (method)
    @GetMapping("/remoteok")

    // public            → Spring can call it
    // List<RemoteOkJob> → it returns a list of jobs shaped by our record
    // remoteOk()        → the method name
    public List<RemoteOkJob> remoteOk() {
        // RECEIVE the request → ASK the client for clean jobs → RETURN them as the response.
        // No API calls, no filtering, no business logic here.
        return remoteOkClient.fetchJobs();
    }
}