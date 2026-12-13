package com.aneesh.rest.client;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Exposes the remote library through this service using the declarative client. */
@RestController
public class BookReportController {

    private final LibraryBooks books;

    public BookReportController(LibraryBooks books) {
        this.books = books;
    }

    @GetMapping("/report/{id}")
    public String report(@PathVariable Long id) {
        BookDto b = books.get(id);
        return b.title() + " (" + b.publishedYear() + ") costs " + b.price();
    }
}
