package com.innovaid.subscriptionmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.model.SubscriptionType;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest(properties = "API_KEY=test-key")
@AutoConfigureMockMvc
@Testcontainers
public class SubscriptionIT {
    @SuppressWarnings("resource")
    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17").withInitScript("schema.sql");

    @SuppressWarnings("unused")
    @DynamicPropertySource
    static void db(DynamicPropertyRegistry r) {
        r.add("DB_URL", postgres::getJdbcUrl);
        r.add("DB_USER", postgres::getUsername);
        r.add("DB_PASSWORD", postgres::getPassword);
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JdbcTemplate jdbcTemplate;


    // fields
    Integer userId;

    @BeforeEach
    void ensureInnovaidGroupExists() {
        jdbcTemplate.update("""
        INSERT INTO "group" ("name") VALUES (?)
        ON CONFLICT ("name") DO NOTHING
        """, "INNOVAID");

        userId = jdbcTemplate.queryForObject(
            "INSERT INTO \"user\" (managed_by) VALUES ('INNOVAID') RETURNING id",
            Integer.class);
    }

    @Test
    void createNewSubscription() throws Exception {
        String body = """
            { "userId": %d, 
            "type": "home", 
            "expiresAt": "2099-12-31", 
            "customerId": 1, 
            "autoRenew": true }
            """.formatted(userId);

        mockMvc.perform(post("/api/subscription")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        .andExpect(status().isOk())
        .andExpect(content().json(body));
    }

    @Test
    void createThenLookupSubscription() throws Exception {
        String licenseKey = jdbcTemplate.queryForObject(
            "INSERT INTO subscription (end_user_id, type, customer_id) " +
            "VALUES (?, 'home', 1) RETURNING license_key",
            String.class, userId);
        
        mockMvc.perform(post("/api/subscription/lookup")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
             { "licenseKey": "%s" }
               """.formatted(licenseKey)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.licenseKey").value(licenseKey));
    }

    @Test
    void catchExpiredSubscription() throws Exception {
        String licenseKey = jdbcTemplate.queryForObject(
            "INSERT INTO subscription (end_user_id, type, customer_id, expires_at) " +
            "VALUES (?, 'home', 1, '2000-12-1') RETURNING license_key",
            String.class, userId);

        mockMvc.perform(post("/api/subscription/is-expired")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
             { "licenseKey": "%s" }
               """.formatted(licenseKey)))
        .andExpect(status().isOk())
        .andExpect(content().string("true"));
    }

    @Test
    void createProductAndSubscriptionThenAssign() throws Exception {
        String licenseKey = jdbcTemplate.queryForObject(
            "INSERT INTO subscription (end_user_id, type, customer_id) " +
            "VALUES (?, 'home', 1) RETURNING license_key",
            String.class, userId);
        int serialNumber = 123;
        jdbcTemplate.update(
            "INSERT INTO product (serial_number) VALUES (?)",
            serialNumber);
        
        mockMvc.perform(post("/api/subscription/assign-product")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            { "licenseKey": "%s", "serialNumber": %d }
            """.formatted(licenseKey, serialNumber)))
        .andExpect(status().isOk());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusType").value("active"));
    }




    
}
