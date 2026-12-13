package com.aneesh.rest.library.web;

import com.aneesh.rest.library.domain.Book;
import com.aneesh.rest.library.dto.*;
import com.aneesh.rest.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books")
public class BookController {

    /** Only these fields may be used in ?sort=. Anything else is a 400, not a 500. */
    private static final Set<String> SORTABLE =
            Set.of("title", "price", "publishedYear", "isbn", "id");

    private final BookService service;
    private final IdempotencyStore idempotency;

    public BookController(BookService service, IdempotencyStore idempotency) {
        this.service = service;
        this.idempotency = idempotency;
    }

    @GetMapping
    @Operation(summary = "Search books with paging and sorting")
    public Page<BookResponse> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal maxPrice,
            @PageableDefault(size = 10, sort = "title") Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot sort by '" + order.getProperty() + "'. Allowed: " + SORTABLE);
            }
        });
        return service.search(title, authorId, maxPrice, pageable).map(BookResponse::from);
    }

    // ---- API versioning: same URL, different "API-Version" header ----

    @GetMapping(path = "/{id}", version = "1")
    @Operation(summary = "Get a book (version 1)")
    public BookResponse getV1(@PathVariable Long id) {
        return BookResponse.from(service.get(id));
    }

    @GetMapping(path = "/{id}", version = "2")
    @Operation(summary = "Get a book with its author embedded (version 2)")
    public BookResponseV2 getV2(@PathVariable Long id) {
        return BookResponseV2.from(service.get(id));
    }

    // ---- Content negotiation: the same resource as XML or JSON ----

    @GetMapping(path = "/{id}", version = "1", produces = MediaType.APPLICATION_XML_VALUE)
    public BookResponse getXml(@PathVariable Long id) {
        return BookResponse.from(service.get(id));
    }

    @GetMapping(path = "/export", produces = "text/csv")
    @Operation(summary = "Export all books as CSV")
    public String exportCsv() {
        StringBuilder csv = new StringBuilder("id,title,isbn,price,publishedYear\n");
        for (Book b : service.search(null, null, null, Pageable.unpaged()).getContent()) {
            csv.append(b.getId()).append(',')
                    .append('"').append(b.getTitle().replace("\"", "\"\"")).append('"').append(',')
                    .append(b.getIsbn()).append(',')
                    .append(b.getPrice()).append(',')
                    .append(b.getPublishedYear()).append('\n');
        }
        return csv.toString();
    }

    @PostMapping
    @Operation(summary = "Create a book; send an Idempotency-Key header to make retries safe")
    public ResponseEntity<BookResponse> create(
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody BookRequest request) {
        Long id = idempotencyKey == null
                ? service.create(request).getId()
                : idempotency.computeIfAbsent(idempotencyKey, () -> service.create(request).getId());
        Book book = service.get(id);
        return ResponseEntity.created(URI.create("/api/books/" + id)).body(BookResponse.from(book));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a book")
    public BookResponse replace(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return BookResponse.from(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Change the title and/or price of a book")
    public BookResponse patch(@PathVariable Long id, @Valid @RequestBody BookPatch patch) {
        return BookResponse.from(service.patch(id, patch));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
