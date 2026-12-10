package com.campustech.hub;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:campustech-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "jwt.secret=" + HubApplicationTests.JWT_SECRET,
        "app.admin.email=admin@example.test",
        "app.admin.password=test-admin-password"
})
@AutoConfigureMockMvc
class HubApplicationTests {
    static final String JWT_SECRET = "campustech-integration-test-key-32-bytes";

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    UserRepository users;
    @Autowired
    PasswordEncoder passwords;

    @Test
    void administratorCreatesUserAndUserCannotCreateAccounts() throws Exception {
        String adminToken = login("ADMIN@example.test", "test-admin-password", "ADMIN");
        String request = """
                {"name":"Participante","email":"participant@example.test","password":"test-user-password","role":"USER"}
                """;
        mvc.perform(post("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("participant@example.test"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        String hash = users.findByEmail("participant@example.test").orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo("test-user-password");
        assertThat(passwords.matches("test-user-password", hash)).isTrue();

        mvc.perform(post("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isConflict());

        String userToken = login("participant@example.test", "test-user-password", "USER");
        mvc.perform(post("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.path").value("/api/users"));

        users.delete(users.findByEmail("participant@example.test").orElseThrow());
        expectUnauthorized(userToken);
    }

    @Test
    void rejectsMissingMalformedExpiredAndWronglySignedTokens() throws Exception {
        mvc.perform(post("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        expectUnauthorized("malformed");
        expectUnauthorized(new JwtService("a-different-test-key-of-at-least-32-bytes", 60000)
                .issue("admin@example.test"));

        var key = new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().subject("admin@example.test")
                .issuedAt(now.minusSeconds(60)).expiresAt(now.minusSeconds(1)).build();
        expectUnauthorized(NimbusJwtEncoder.withSecretKey(key).build()
                .encode(JwtEncoderParameters.from(claims)).getTokenValue());
    }

    @Test
    void checksCredentialsAndAllowsLocalCorsPreflight() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@example.test","password":"incorrect"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"));

        mvc.perform(options("/api/users").header(HttpHeaders.ORIGIN, "http://localhost:5500")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5500"));
    }

    private String login(String email, String password, String role) throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.createObjectNode().put("email", email).put("password", password).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value(role))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("token").stringValue();
    }

    private void expectUnauthorized(String token) throws Exception {
        mvc.perform(post("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/users"));
    }
}
