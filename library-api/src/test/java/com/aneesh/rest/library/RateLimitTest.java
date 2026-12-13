package com.aneesh.rest.library;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest(properties = "library.rate-limit.per-minute=3")
@AutoConfigureMockMvc
class RateLimitTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void fourthRequestInAMinuteIsRejected() {
        for (int i = 0; i < 3; i++) {
            assertThat(mvc.get().uri("/api/authors")).hasStatusOk();
        }
        assertThat(mvc.get().uri("/api/authors")).hasStatus(429);
    }
}
