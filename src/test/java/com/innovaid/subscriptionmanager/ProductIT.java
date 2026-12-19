package com.innovaid.subscriptionmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "API_KEY=test-key")
@AutoConfigureMockMvc
@Testcontainers
class ProductIT {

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

  @Test
  void createProduct_thenDuplicate_returns409() throws Exception {
    String body = """
        { "serialNumber": 123 }
        """;

    mockMvc.perform(post("/api/product")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isOk());

    mockMvc.perform(post("/api/product")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isConflict());
  }

  @Test
  void withoutApiKey_isRejected() throws Exception {
    mockMvc.perform(get("/api/product/123"))
        .andExpect(status().is4xxClientError());
  }
}