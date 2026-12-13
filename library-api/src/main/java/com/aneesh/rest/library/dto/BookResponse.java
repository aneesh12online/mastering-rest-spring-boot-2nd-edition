package com.aneesh.rest.library.dto;

import com.aneesh.rest.library.domain.Book;
import java.math.BigDecimal;

/** Version 1 of the book representation. */
public record BookResponse(Long id, String title, String isbn, BigDecimal price,
                           int publishedYear, Long authorId) {

    public static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(), b.getPrice(),
                b.getPublishedYear(), b.getAuthor().getId());
    }
}
