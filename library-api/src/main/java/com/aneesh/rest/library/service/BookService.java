package com.aneesh.rest.library.service;

import com.aneesh.rest.library.domain.*;
import com.aneesh.rest.library.dto.*;
import com.aneesh.rest.library.error.DuplicateResourceException;
import com.aneesh.rest.library.error.ResourceNotFoundException;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository books;
    private final AuthorRepository authors;

    public BookService(BookRepository books, AuthorRepository authors) {
        this.books = books;
        this.authors = authors;
    }

    public Page<Book> search(String title, Long authorId, BigDecimal maxPrice, Pageable pageable) {
        return books.search(title, authorId, maxPrice, pageable);
    }

    public Book get(Long id) {
        return books.findWithAuthorById(id).orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    @Transactional
    public Book create(BookRequest r) {
        if (books.existsByIsbn(r.isbn())) {
            throw new DuplicateResourceException("A book with ISBN " + r.isbn() + " already exists");
        }
        Author author = authors.findById(r.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", r.authorId()));
        return books.save(new Book(r.title(), r.isbn(), r.price(), r.publishedYear(), author));
    }

    @Transactional
    public Book replace(Long id, BookRequest r) {
        Book b = get(id);
        Author author = authors.findById(r.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", r.authorId()));
        b.setTitle(r.title());
        b.setIsbn(r.isbn());
        b.setPrice(r.price());
        b.setPublishedYear(r.publishedYear());
        b.setAuthor(author);
        return b;
    }

    @Transactional
    public Book patch(Long id, BookPatch p) {
        Book b = get(id);
        if (p.title() != null) b.setTitle(p.title());
        if (p.price() != null) b.setPrice(p.price());
        return b;
    }

    @Transactional
    public void delete(Long id) {
        books.delete(get(id));
    }
}
