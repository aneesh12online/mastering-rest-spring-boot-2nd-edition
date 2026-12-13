package com.aneesh.rest.secure;

import static org.assertj.core.api.Assertions.assertThat;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTest {

    @Autowired
    MockMvcTester mvc;

    private String basic(String user, String pass) {
        HttpHeaders h = new HttpHeaders();
        h.setBasicAuth(user, pass);
        return h.getFirst(HttpHeaders.AUTHORIZATION);
    }

    private String tokenFor(String user) throws Exception {
        String body = mvc.post().uri("/auth/token").header(HttpHeaders.AUTHORIZATION, basic(user, "password"))
                .exchange().getResponse().getContentAsString();
        return JsonMapper.builder().build().readTree(body).get("accessToken").asText();
    }

    @Test
    void publicEndpointNeedsNoCredentials() {
        assertThat(mvc.get().uri("/api/public/ping")).hasStatusOk();
    }

    @Test
    void basicAuthWorksAndWrongPasswordIs401() {
        assertThat(mvc.get().uri("/api/basic/me").header(HttpHeaders.AUTHORIZATION, basic("alice", "password")))
                .hasStatusOk().bodyJson().extractingPath("$.username").isEqualTo("alice");
        assertThat(mvc.get().uri("/api/basic/me").header(HttpHeaders.AUTHORIZATION, basic("alice", "wrong")))
                .hasStatus(401);
        assertThat(mvc.get().uri("/api/basic/me")).hasStatus(401);
    }

    @Test
    void jwtLoginThenBearerAccess() throws Exception {
        String jwt = tokenFor("alice");
        assertThat(mvc.get().uri("/api/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .hasStatusOk().bodyJson().extractingPath("$.authorities").asArray()
                .contains("ROLE_USER");
        assertThat(mvc.get().uri("/api/me")).hasStatus(401);
        assertThat(mvc.get().uri("/api/me").header(HttpHeaders.AUTHORIZATION, "Bearer not.a.jwt")).hasStatus(401);
    }

    @Test
    void jwtIsNotAcceptedOnBasicEndpoints() throws Exception {
        String jwt = tokenFor("alice");
        assertThat(mvc.get().uri("/api/basic/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .hasStatus(401);
    }

    @Test
    void rolesDecideWhoMayDelete() throws Exception {
        String alice = tokenFor("alice");
        String bob = tokenFor("bob");
        assertThat(mvc.delete().uri("/api/reports/monthly").header(HttpHeaders.AUTHORIZATION, "Bearer " + alice))
                .hasStatus(403);
        assertThat(mvc.delete().uri("/api/reports/monthly").header(HttpHeaders.AUTHORIZATION, "Bearer " + bob))
                .hasStatusOk();
        assertThat(mvc.get().uri("/api/reports").header(HttpHeaders.AUTHORIZATION, "Bearer " + alice))
                .hasStatusOk();
    }

    @Test
    void tokenEndpointRequiresBasicLogin() {
        assertThat(mvc.post().uri("/auth/token")).hasStatus(401);
    }
}
