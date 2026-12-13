package com.aneesh.rest.client;

import java.util.Optional;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/** The same call written by hand with RestClient, showing error handling. */
@Service
public class LibraryGateway {

    public static class LibraryUnavailableException extends RuntimeException {
        public LibraryUnavailableException(String message) {
            super(message);
        }
    }

    private final RestClient client;

    public LibraryGateway(RestClient.Builder builder,
                          @org.springframework.beans.factory.annotation.Value("${library.base-url:http://localhost:8080}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    /** Returns empty for 404, throws a clear exception for 5xx. */
    public Optional<BookDto> findBook(long id) {
        return client.get().uri("/api/books/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .exchange((request, response) -> {
                    HttpStatusCode status = response.getStatusCode();
                    if (status.value() == 404) {
                        return Optional.<BookDto>empty();
                    }
                    if (status.is5xxServerError()) {
                        throw new LibraryUnavailableException("Library API answered " + status.value());
                    }
                    if (status.is4xxClientError()) {
                        ProblemDetail pd = response.bodyTo(ProblemDetail.class);
                        throw new IllegalArgumentException(pd == null ? "Bad request" : pd.getDetail());
                    }
                    return Optional.ofNullable(response.bodyTo(BookDto.class));
                });
    }
}
