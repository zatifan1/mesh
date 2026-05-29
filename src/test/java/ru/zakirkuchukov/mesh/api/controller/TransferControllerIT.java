package ru.zakirkuchukov.mesh.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class TransferControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("postgres")
            .withUsername("zatifan")
            .withPassword("zatifan");

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl() + "&currentSchema=testapp_mesh");
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.default-schema", () -> "testapp_mesh");
        registry.add("spring.flyway.schemas", () -> "testapp_mesh");
        registry.add("jwt.secret", () -> "test-secret-key-test-secret-key-123");
        registry.add("jwt.expiration-seconds", () -> "3600");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetBalances() {
        jdbcTemplate.update("update testapp_mesh.account set balance = 1000.00 where user_id = 1001");
        jdbcTemplate.update("update testapp_mesh.account set balance = 500.00 where user_id = 1002");
    }

    @Test
    void transferShouldReturnUnauthorizedWithoutJwt() throws Exception {
        mockMvc.perform(post("/api/v1/transfers")
                        .contentType("application/json")
                        .content("{\"toUserId\":1002,\"value\":10.00}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void transferShouldMoveBalancesForAuthorizedUser() throws Exception {
        String token = issueToken("zakir.kuchukov@example.com", "password01");

        mockMvc.perform(post("/api/v1/transfers")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{\"toUserId\":1002,\"value\":125.50}"))
                .andExpect(status().isNoContent());

        BigDecimal senderBalance = jdbcTemplate.queryForObject(
                "select balance from testapp_mesh.account where user_id = 1001",
                BigDecimal.class
        );
        BigDecimal receiverBalance = jdbcTemplate.queryForObject(
                "select balance from testapp_mesh.account where user_id = 1002",
                BigDecimal.class
        );

        org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("874.50"), senderBalance);
        org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("625.50"), receiverBalance);
    }

    private String issueToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/token")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode payload = objectMapper.readTree(result.getResponse().getContentAsString());
        return payload.get("token").asText();
    }
}
