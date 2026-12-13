package com.aneesh.rest.library.web;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

import com.aneesh.rest.library.dto.BookResponse;
import com.aneesh.rest.library.service.BookService;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.web.bind.annotation.*;

/** The same book, but with hypermedia links (HAL) so clients can discover related URLs. */
@RestController
@RequestMapping("/api/hal/books")
public class BookHateoasController {

    private final BookService service;

    public BookHateoasController(BookService service) {
        this.service = service;
    }

    @GetMapping(path = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public EntityModel<BookResponse> get(@PathVariable Long id) {
        BookResponse book = BookResponse.from(service.get(id));
        return EntityModel.of(book,
                linkTo(BookHateoasController.class).slash(id).withSelfRel(),
                linkTo(AuthorController.class).slash(book.authorId()).withRel("author"),
                linkTo(AuthorController.class).slash(book.authorId()).slash("books").withRel("author-books"));
    }
}
