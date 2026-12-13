package com.aneesh.rest.client;

import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

@Configuration
@EnableResilientMethods
class ResilienceConfig {
}

/** Spring Framework 7 ships @Retryable: a failed call is repeated before the error reaches the caller. */
@Service
public class ResilientLibrary {

    private final LibraryGateway gateway;
    private final AtomicInteger attempts = new AtomicInteger();

    public int attempts() {
        return attempts.get();
    }

    public ResilientLibrary(LibraryGateway gateway) {
        this.gateway = gateway;
    }

    @Retryable(includes = LibraryGateway.LibraryUnavailableException.class, maxRetries = 2, delay = 10)
    public BookDto bookOrFail(long id) {
        attempts.incrementAndGet();
        return gateway.findBook(id).orElseThrow(() -> new IllegalStateException("No book " + id));
    }
}
