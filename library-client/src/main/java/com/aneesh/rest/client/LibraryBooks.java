package com.aneesh.rest.client;

import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.bind.annotation.PathVariable;

/** A declarative HTTP client: Spring generates the implementation from this interface. */
@HttpExchange("/api/books")
public interface LibraryBooks {

    @GetExchange("/{id}")
    BookDto get(@PathVariable Long id);
}
