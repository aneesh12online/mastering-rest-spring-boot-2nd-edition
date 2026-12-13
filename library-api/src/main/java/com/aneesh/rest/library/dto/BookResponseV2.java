package com.aneesh.rest.library.dto;

import com.aneesh.rest.library.domain.Book;
import java.math.BigDecimal;

/** Version 2 embeds the author instead of exposing only its id. */
public record BookResponseV2(Long id, String title, String isbn, BigDecimal price,
                             int publishedYear, AuthorResponse author) {

    public static BookResponseV2 from(Book b) {
        return new BookResponseV2(b.getId(), b.getTitle(), b.getIsbn(), b.getPrice(),
                b.getPublishedYear(), AuthorResponse.from(b.getAuthor()));
    }
}
