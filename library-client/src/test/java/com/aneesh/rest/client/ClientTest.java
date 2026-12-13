package com.aneesh.rest.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Runs against a tiny fake Library API started with the JDK's built-in HTTP server. */
@SpringBootTest
class ClientTest {

    static HttpServer server;

    @BeforeAll
    static void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api/books/1", ex -> reply(ex, 200,
                "{\"id\":1,\"title\":\"Fake Book\",\"isbn\":\"978-0-306-40615-7\",\"price\":9.5,\"publishedYear\":2020,\"authorId\":1}"));
        server.createContext("/api/books/404", ex -> reply(ex, 404, "{\"title\":\"Not found\"}"));
        server.createContext("/api/books/500", ex -> reply(ex, 500, "{}"));
        server.start();
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    static void reply(com.sun.net.httpserver.HttpExchange ex, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, body.length);
        ex.getResponseBody().write(body);
        ex.close();
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        String url = "http://localhost:" + server.getAddress().getPort();
        registry.add("spring.http.serviceclient.library.base-url", () -> url);
        registry.add("library.base-url", () -> url);
    }

    @Autowired
    LibraryBooks declarative;

    @Autowired
    LibraryGateway gateway;

    @Autowired
    ResilientLibrary resilient;

    @Test
    void retryableRepeatsFailedCalls() {
        assertThatThrownBy(() -> resilient.bookOrFail(500)).isInstanceOf(Exception.class);
        assertThat(resilient.attempts()).isEqualTo(3);
    }

    @Test
    void declarativeClientReadsBook() {
        assertThat(declarative.get(1L).title()).isEqualTo("Fake Book");
    }

    @Test
    void restClientGatewayHandlesAllOutcomes() {
        assertThat(gateway.findBook(1).orElseThrow().publishedYear()).isEqualTo(2020);
        assertThat(gateway.findBook(404)).isEmpty();
        assertThatThrownBy(() -> gateway.findBook(500))
                .isInstanceOf(LibraryGateway.LibraryUnavailableException.class);
    }
}
