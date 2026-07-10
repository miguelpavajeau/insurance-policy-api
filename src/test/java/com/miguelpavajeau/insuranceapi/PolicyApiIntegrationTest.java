package com.miguelpavajeau.insuranceapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end integration test against a real PostgreSQL database in Docker
 * (Testcontainers). Exercises Flyway migrations, Hibernate schema validation,
 * JWT security and the full policy CRUD flow.
 * <p>
 * Requires a running Docker daemon. Runs unchanged in CI (GitHub Actions provides Docker).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PolicyApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.secretKey", () -> "integration-test-secret");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullPolicyLifecycleFlow() throws Exception {

        // 1. Register a user.
        final String registration = """
                {"name":"Miguel","email":"miguel@example.com","username":"miguel","password":"secret123"}
                """;
        mockMvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isCreated());

        // 2. Log in and capture the JWT.
        final String login = """
                {"username":"miguel","password":"secret123"}
                """;
        final String loginBody = mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        final String token = objectMapper.readTree(loginBody).get("token").asText();
        final String bearer = "Bearer " + token;

        // 3. Reject an unauthenticated request.
        mockMvc.perform(get("/api/v1/policies"))
                .andExpect(status().isUnauthorized());

        // 4. Create a policy — it must start as QUOTED.
        final String policy = """
                {"policyNumber":"POL-2026-0001","policyholderName":"Ana García",
                 "productType":"TERM_LIFE","sumInsured":100000.00,"premium":1200.00,
                 "currency":"MXN","effectiveDate":"2026-01-01"}
                """;
        final String createdBody = mockMvc.perform(post("/api/v1/policies")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content(policy))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("QUOTED")))
                .andExpect(jsonPath("$.policyNumber", is("POL-2026-0001")))
                .andReturn().getResponse().getContentAsString();
        final JsonNode created = objectMapper.readTree(createdBody);
        final long policyId = created.get("id").asLong();

        // 5. Fetch it back.
        mockMvc.perform(get("/api/v1/policies/" + policyId).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyholderName", is("Ana García")));

        // 6. Transition it to ISSUED.
        mockMvc.perform(patch("/api/v1/policies/" + policyId + "/status")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ISSUED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ISSUED")));

        // 7. It appears in the paged list.
        mockMvc.perform(get("/api/v1/policies").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].policyNumber", is("POL-2026-0001")));
    }

    @Test
    void validationRejectsBadPolicy() throws Exception {
        // Register + login inline for an authenticated request.
        mockMvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"V\",\"email\":\"v@example.com\",\"username\":\"validator\",\"password\":\"secret123\"}"));
        final String loginBody = mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"validator\",\"password\":\"secret123\"}"))
                .andReturn().getResponse().getContentAsString();
        final String bearer = "Bearer " + objectMapper.readTree(loginBody).get("token").asText();

        // Negative sum insured and missing currency -> 400.
        final String bad = """
                {"policyNumber":"POL-BAD","policyholderName":"Bad","productType":"TERM_LIFE",
                 "sumInsured":-5,"premium":10,"currency":"","effectiveDate":"2026-01-01"}
                """;
        mockMvc.perform(post("/api/v1/policies").header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest());
    }

}
