package com.aneesh.rest.library;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiTest {

    @Autowired
    MockMvcTester mvc;

    private static final String NEW_BOOK = """
            {"title":"REST in Practice","isbn":"%s","price":19.99,"publishedYear":2024,"authorId":1}
            """;

    @Test
    void getBookV1AndV2() {
        assertThat(mvc.get().uri("/api/books/1")).hasStatusOk()
                .bodyJson().extractingPath("$.authorId").isEqualTo(1);
        assertThat(mvc.get().uri("/api/books/1").header("API-Version", "2")).hasStatusOk()
                .bodyJson().extractingPath("$.author.name").isEqualTo("Ada Lovelace");
    }

    @Test
    void unsupportedApiVersionIsRejected() {
        assertThat(mvc.get().uri("/api/books/1").header("API-Version", "9")).hasStatus(400);
    }

    @Test
    void missingBookReturnsProblemDetail() {
        assertThat(mvc.get().uri("/api/books/999"))
                .hasStatus(404)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.title").isEqualTo("Resource not found");
    }

    @Test
    void invalidBookListsEveryViolation() {
        assertThat(mvc.post().uri("/api/books").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"isbn\":\"123\",\"price\":-1,\"publishedYear\":1,\"authorId\":1}"))
                .hasStatus(400)
                .bodyJson().extractingPath("$.errors.length()").isEqualTo(4);
    }

    @Test
    void createReturns201WithLocationAndDuplicateReturns409() {
        String body = NEW_BOOK.formatted("978-1-4028-9462-6");
        var created = mvc.post().uri("/api/books").contentType(MediaType.APPLICATION_JSON).content(body).exchange();
        assertThat(created).hasStatus(201);
        assertThat(created).headers().containsHeader(HttpHeaders.LOCATION);
        assertThat(mvc.post().uri("/api/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .hasStatus(409);
    }

    @Test
    void idempotencyKeyPreventsDuplicates() {
        String body = NEW_BOOK.formatted("978-0-596-52068-7");
        var first = mvc.post().uri("/api/books").header("Idempotency-Key", "key-1")
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
        var second = mvc.post().uri("/api/books").header("Idempotency-Key", "key-1")
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
        assertThat(first).hasStatus(201);
        assertThat(second).hasStatus(201);
        assertThat(second.getResponse().getHeader(HttpHeaders.LOCATION))
                .isEqualTo(first.getResponse().getHeader(HttpHeaders.LOCATION));
    }

    @Test
    void patchChangesOnlyTheGivenFields() {
        assertThat(mvc.patch().uri("/api/books/2").contentType(MediaType.APPLICATION_JSON)
                .content("{\"price\":45.00}")).hasStatusOk()
                .bodyJson().extractingPath("$.title").isEqualTo("The Compiler Handbook");
    }

    @Test
    void searchIsPagedWithStableJson() {
        assertThat(mvc.get().uri("/api/books?size=2&sort=title,desc")).hasStatusOk()
                .bodyJson().extractingPath("$.page.size").isEqualTo(2);
    }

    @Test
    void unknownSortFieldIsABadRequest() {
        assertThat(mvc.get().uri("/api/books?sort=nope")).hasStatus(400);
    }

    @Test
    void searchFiltersByTitle() {
        assertThat(mvc.get().uri("/api/books?title=compiler")).hasStatusOk()
                .bodyJson().extractingPath("$.content.length()").isEqualTo(1);
    }

    @Test
    void etagGivesNotModified() {
        var first = mvc.get().uri("/api/authors/1").exchange();
        String etag = first.getResponse().getHeader(HttpHeaders.ETAG);
        assertThat(etag).isNotNull();
        assertThat(mvc.get().uri("/api/authors/1").header(HttpHeaders.IF_NONE_MATCH, etag)).hasStatus(304);
    }

    @Test
    void csvExportAndXmlNegotiation() {
        assertThat(mvc.get().uri("/api/books/export").accept("text/csv")).hasStatusOk()
                .bodyText().startsWith("id,title,isbn,price,publishedYear");
        assertThat(mvc.get().uri("/api/books/1").accept(MediaType.APPLICATION_XML)).hasStatusOk()
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_XML);
        assertThat(mvc.get().uri("/api/books/1").accept(MediaType.TEXT_PLAIN)).hasStatus(406);
    }

    @Test
    void coverUploadAndDownload() {
        byte[] png = "not-really-a-png".getBytes(StandardCharsets.UTF_8);
        var file = new MockMultipartFile("file", "cover.png", "image/png", png);
        assertThat(mvc.put().uri("/api/books/3/cover").multipart().file(file)).hasStatus(204);
        var res = mvc.get().uri("/api/books/3/cover").exchange();
        assertThat(res).hasStatusOk().hasContentType(MediaType.IMAGE_PNG);
        var bad = new MockMultipartFile("file", "x.txt", "text/plain", png);
        assertThat(mvc.put().uri("/api/books/3/cover").multipart().file(bad)).hasStatus(415);
    }

    @Test
    void hateoasLinks() {
        assertThat(mvc.get().uri("/api/hal/books/1").accept("application/hal+json")).hasStatusOk()
                .bodyJson().extractingPath("$._links.author.href").asString().endsWith("/api/authors/1");
    }

    @Test
    void openApiDocumentAndActuatorHealth() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk();
        assertThat(mvc.get().uri("/actuator/health")).hasStatusOk();
    }
}
