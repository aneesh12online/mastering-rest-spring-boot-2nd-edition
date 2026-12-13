package com.aneesh.rest.library.web;

import com.aneesh.rest.library.error.ResourceNotFoundException;
import com.aneesh.rest.library.service.BookService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** File upload and download: one cover image per book. */
@RestController
@RequestMapping("/api/books/{id}/cover")
public class CoverController {

    private final BookService books;
    private final Path dir;

    public CoverController(BookService books, @Value("${library.upload-dir}") String uploadDir) throws IOException {
        this.books = books;
        this.dir = Files.createDirectories(Path.of(uploadDir));
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> upload(@PathVariable Long id, @RequestParam("file") MultipartFile file)
            throws IOException, HttpMediaTypeNotSupportedException {
        books.get(id);
        String type = file.getContentType();
        if (type == null || !(type.equals(MediaType.IMAGE_PNG_VALUE) || type.equals(MediaType.IMAGE_JPEG_VALUE))) {
            throw new HttpMediaTypeNotSupportedException(
                    "Only PNG and JPEG covers are accepted");
        }
        // The file name is chosen by the server, never taken from the client (path traversal).
        Files.write(dir.resolve("book-" + id + ".img"), file.getBytes());
        Files.writeString(dir.resolve("book-" + id + ".type"), type);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
        books.get(id);
        Path img = dir.resolve("book-" + id + ".img");
        if (!Files.exists(img)) {
            throw new ResourceNotFoundException("Cover of book", id);
        }
        MediaType type = MediaType.parseMediaType(Files.readString(dir.resolve("book-" + id + ".type")));
        return ResponseEntity.ok().contentType(type).body(new PathResource(img));
    }
}
