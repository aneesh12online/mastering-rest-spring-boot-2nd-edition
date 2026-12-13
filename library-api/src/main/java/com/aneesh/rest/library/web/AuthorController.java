package com.aneesh.rest.library.web;

import com.aneesh.rest.library.domain.Author;
import com.aneesh.rest.library.dto.AuthorRequest;
import com.aneesh.rest.library.dto.AuthorResponse;
import com.aneesh.rest.library.dto.BookResponse;
import com.aneesh.rest.library.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authors")
@Tag(name = "Authors")
public class AuthorController {

    private final AuthorService service;

    public AuthorController(AuthorService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all authors")
    public List<AuthorResponse> list() {
        return service.findAll().stream().map(AuthorResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one author")
    public AuthorResponse get(@PathVariable Long id) {
        return AuthorResponse.from(service.get(id));
    }

    @GetMapping("/{id}/books")
    @Operation(summary = "List the books of an author, oldest first")
    public List<BookResponse> books(@PathVariable Long id) {
        return service.booksOf(id).stream().map(BookResponse::from).toList();
    }

    @PostMapping
    @Operation(summary = "Create an author")
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        Author created = service.create(request);
        URI location = URI.create("/api/authors/" + created.getId());
        return ResponseEntity.created(location).body(AuthorResponse.from(created));
    }
}
