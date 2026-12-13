package com.aneesh.rest.hello;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void helloReturnsPlainText() {
        assertThat(mvc.get().uri("/hello")).hasStatusOk().bodyText().isEqualTo("Hello, REST!");
    }

    @Test
    void helloNameReturnsJson() {
        assertThat(mvc.get().uri("/hello/Ada")).hasStatusOk()
                .bodyJson().extractingPath("$.message").isEqualTo("Hello, Ada!");
    }
}
