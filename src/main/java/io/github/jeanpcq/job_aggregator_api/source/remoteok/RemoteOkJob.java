// https://remoteok.com/api

// PACKAGE: which folder this file lives in. Must match the path:
// src/main/java/io/github/jeanpcq/job+aggregator_api/source/remoteok/
package io.github.jeanpcq.job_aggregator_api.source.remoteok;

// IMPORTS: tools from other libraries that file file uses.
// Jackson is the library Spring uses to convert JSON <-> Java Objects
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; //lets us skip JSON field we don't map
import com.fasterxml.jackson.annotation.JsonProperty; //maps a JSON key to a differently named field
import java.util.List; // Java's ordered collection, used for "tags"

// Annotation on the whole record:
// RemoteOk sends 16 fields per job; we only map 9. This tell Jackson "skip any JSON key that has no matching field instead of throwing an error"
@JsonIgnoreProperties(ignoreUnknown = true)

public record RemoteOkJob (
    String id,
    String position,
    String company,
    List<String> tags,
    String location,
    @JsonProperty("salary_min") Integer salaryMin,
    @JsonProperty("Salary_max") Integer salaryMax,
    String date,
    String url

) {} //Record Body: empty, because the header above already defines everything
