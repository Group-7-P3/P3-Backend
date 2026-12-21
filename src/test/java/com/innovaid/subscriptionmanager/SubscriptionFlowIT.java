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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = "API_KEY=test-key")
@AutoConfigureMockMvc
@Testcontainers

public class SubscriptionFlowIT {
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
  
  @BeforeEach
  void ensureInnovaidGroupExists() {
    jdbcTemplate.update("""
      INSERT INTO "group" ("name") VALUES (?)
      ON CONFLICT ("name") DO NOTHING
      """, "INNOVAID");
  }

  @Test
    void fullSubscriptionFlow() throws Exception {
        // 1. Create a user and save its generated id
        String userBody = """
            { "managedBy": "INNOVAID" }
            """;

        String userResponse = mockMvc.perform(post("/api/user")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int createdId = objectMapper.readTree(userResponse).get("id").asInt();

        // 2. Create a product and verify it starts as inactive
        int serialNumber = 456;
        String productBody = """
            { "serialNumber": %d }
            """.formatted(serialNumber);

        mockMvc.perform(post("/api/product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productBody))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serialNumber").value(serialNumber))
                .andExpect(jsonPath("$.statusType").value("inactive"));

        // 3. Create a subscription for that user and save its generated licenseKey
        String subscriptionBody = """
            {
              "userId": %d,
              "type": "home",
              "expiresAt": "2099-12-31",
              "customerId": 1,
              "autoRenew": true
            }
            """.formatted(createdId);


        String subscriptionResponse = mockMvc.perform(post("/api/subscription")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(subscriptionBody))
                .andExpect(status().isOk())
                .andExpect(content().json(subscriptionBody))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String licenseKey = objectMapper.readTree(subscriptionResponse).get("licenseKey").asString();
        mockMvc.perform(get("/api/subscription?userId=%d".formatted(createdId))
        .header("X-API-Key", "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].licenseKey").value(licenseKey));

        // 5. 
        String paymentBody = """
            {
                "licenseKey": "%s",
                "paymentProvider": "Stripe",
                "externalPaymentReference": "pay_12345"
            }
        """.formatted(licenseKey);
        mockMvc.perform(post("/api/subscription/link-payment")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(paymentBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paymentProvider").value("stripe"))
        .andExpect(jsonPath("$.externalPaymentReference").value("pay_12345"));
    

        // 6. Look up the subscription using the saved licenseKey
        mockMvc.perform(post("/api/subscription/lookup")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "%s" }
                    """.formatted(licenseKey)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licenseKey").value(licenseKey));

        // 7. Assign the product to the subscription and verify the product becomes active
        mockMvc.perform(post("/api/subscription/assign-product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "%s", "serialNumber": %d }
                    """.formatted(licenseKey, serialNumber)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusType").value("active"));

        // 8. Verify the subscription (expiresAt 2099-12-31) is not expired
        mockMvc.perform(post("/api/subscription/is-expired")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "%s" }
                    """.formatted(licenseKey)))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }
  
    @Test
     void expiredSubscription_blocksAssignment() throws Exception {
        String userBody = """
            { "managedBy": "INNOVAID" }
            """;

        String userResponse = mockMvc.perform(post("/api/user")
            .header("X-API-Key", "test-key")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userBody))
            .andExpect(status().isOk())
             .andReturn()
            .getResponse()
            .getContentAsString();
        
        int createdId = objectMapper.readTree(userResponse).get("id").asInt();

        int serialNumber = 789;
        String productBody = """
            { "serialNumber": %d }
            """.formatted(serialNumber);
        
        mockMvc.perform(post("/api/product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productBody))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serialNumber").value(serialNumber))
                .andExpect(jsonPath("$.statusType").value("inactive"));

        String subscriptionBody = """
            {
            "userId": %d,
            "type": "home",
            "expiresAt": "2099-12-31",
            "customerId": 1,
            "autoRenew": true
            }
        """.formatted(createdId);


        String subscriptionResponse = mockMvc.perform(post("/api/subscription")
            .header("X-API-Key", "test-key")
            .contentType(MediaType.APPLICATION_JSON)
            .content(subscriptionBody))
            .andExpect(status().isOk())
            .andExpect(content().json(subscriptionBody))
            .andReturn()
            .getResponse()
            .getContentAsString();

        String licenseKey = objectMapper.readTree(subscriptionResponse).get("licenseKey").asString();

        jdbcTemplate.update("""
            UPDATE "subscription"
            SET "expires_at" = DATE '2000-12-01'
            WHERE "license_key" = ?
        """, licenseKey);

        mockMvc.perform(post("/api/subscription/is-expired")
            .header("X-API-Key", "test-key")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "%s" }
                    """.formatted(licenseKey)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(post("/api/subscription/assign-product")
            .header("X-API-Key", "test-key")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "%s", "serialNumber": %d }
            """.formatted(licenseKey, serialNumber)))
               .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusType").value("inactive"));
    }

    @Test
    void doubleAssignment_returnsConflict() throws Exception {
        int serialNumber = 1001;
        String productBody = """
            { "serialNumber": %d }
            """.formatted(serialNumber);
         mockMvc.perform(post("/api/product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productBody))
                .andExpect(status().isOk());


         String userBody = """
            { "managedBy": "INNOVAID" }
            """;

        String userResponse = mockMvc.perform(post("/api/user")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int createdId = objectMapper.readTree(userResponse).get("id").asInt();

        String subscriptionBody = """
            {
              "userId": %d,
              "type": "home",
              "expiresAt": "2099-12-31",
              "customerId": 1,
              "autoRenew": true
            }
            """.formatted(createdId);

        String subscriptionResponse1 = mockMvc.perform(post("/api/subscription")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(subscriptionBody))
                .andExpect(status().isOk())
                .andExpect(content().json(subscriptionBody))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Create first license key
        String licenseKey1 = objectMapper.readTree(subscriptionResponse1).get("licenseKey").asString();
        mockMvc.perform(get("/api/subscription?userId=%d".formatted(createdId))
        .header("X-API-Key", "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].licenseKey").value(licenseKey1));

        String subscriptionResponse2 = mockMvc.perform(post("/api/subscription")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(subscriptionBody))
                .andExpect(status().isOk())
                .andExpect(content().json(subscriptionBody))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Create second license key
        String licenseKey2 = objectMapper.readTree(subscriptionResponse2).get("licenseKey").asString();
        mockMvc.perform(get("/api/subscription?userId=%d".formatted(createdId))
        .header("X-API-Key", "test-key"))
        .andExpect(status().isOk());

        // 1. assign-product call
        mockMvc.perform(post("/api/subscription/assign-product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "%s", "serialNumber": %d }
                    """.formatted(licenseKey1, serialNumber)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusType").value("active"));

        // 2. assign-product call
        mockMvc.perform(post("/api/subscription/assign-product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "%s", "serialNumber": %d }
                    """.formatted(licenseKey1, serialNumber)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusType").value("active"));

        // 3. assign-product call
        mockMvc.perform(post("/api/subscription/assign-product")
                .header("X-API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "%s", "serialNumber": %d }
                    """.formatted(licenseKey2, serialNumber)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/product/%d".formatted(serialNumber))
                .header("X-API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusType").value("active"));
    }
}


