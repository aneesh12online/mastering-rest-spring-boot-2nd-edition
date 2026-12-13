package com.aneesh.rest.library.service;

import com.aneesh.rest.library.domain.*;
import com.aneesh.rest.library.dto.AuthorRequest;
import com.aneesh.rest.library.error.DuplicateResourceException;
import com.aneesh.rest.library.error.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authors;
    private final BookRepository books;

    public AuthorService(AuthorRepository authors, BookRepository books) {
        this.authors = authors;
        this.books = books;
    }

    public List<Author> findAll() {
        return authors.findAll();
    }

    public Author get(Long id) {
        return authors.findById(id).orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }

    public List<Book> booksOf(Long id) {
        get(id);
        return books.findByAuthorIdOrderByPublishedYearAsc(id);
    }

    @Transactional
    public Author create(AuthorRequest r) {
        if (authors.existsByEmail(r.email())) {
            throw new DuplicateResourceException("An author with e-mail " + r.email() + " already exists");
        }
        return authors.save(new Author(r.name(), r.email()));
    }
}
