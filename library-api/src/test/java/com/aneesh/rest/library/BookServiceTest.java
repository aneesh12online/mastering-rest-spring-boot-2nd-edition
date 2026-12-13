package com.aneesh.rest.library;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aneesh.rest.library.domain.*;
import com.aneesh.rest.library.dto.BookRequest;
import com.aneesh.rest.library.error.DuplicateResourceException;
import com.aneesh.rest.library.error.ResourceNotFoundException;
import com.aneesh.rest.library.service.BookService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** A plain unit test: no Spring, no database. Mockito replaces the repositories. */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository books;

    @Mock
    AuthorRepository authors;

    @InjectMocks
    BookService service;

    private final BookRequest request =
            new BookRequest("Title", "978-0-306-40615-7", new BigDecimal("9.99"), 2020, 1L);

    @Test
    void createRejectsDuplicateIsbn() {
        when(books.existsByIsbn("978-0-306-40615-7")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(books, never()).save(any());
    }

    @Test
    void createFailsWhenAuthorIsMissing() {
        when(books.existsByIsbn(any())).thenReturn(false);
        when(authors.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Author with id 1");
    }

    @Test
    void createSavesTheBook() {
        Author author = new Author("Ada", "ada@example.com");
        when(books.existsByIsbn(any())).thenReturn(false);
        when(authors.findById(1L)).thenReturn(Optional.of(author));
        when(books.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book saved = service.create(request);

        assertThat(saved.getTitle()).isEqualTo("Title");
        assertThat(saved.getAuthor()).isSameAs(author);
    }
}
