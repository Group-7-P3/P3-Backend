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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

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

  @Test
  void wrongApiKey_isRejected() throws Exception {
    mockMvc.perform(
      get("/api/product/123")
        .header("X-API-Key", "ThisIsNotTheRightKey"))
        .andExpect(status().is4xxClientError());
  }
  /**
   * verifies that a new created product can be retrieved via. GET
   * First it sends a POST request with a unique serialNumber (456 just cause) and
   * a valid API key
   * expecting HTTP 200 to conform creation
   * Then it sends a GET request for that serial Number and asserts the returned
   * JSON
   * body contains the matching serialNumber value.
   */
  @Test
  void getProduct_afterCreate_returnsProduct() throws Exception {
    String body = """
          { "serialNumber": 456 }
        """;

    mockMvc.perform(post("/api/product")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        .andExpect(status().isOk());

    mockMvc.perform(get("/api/product/456")
        .header("X-API-Key", "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.serialNumber").value(456));
  }

  /**
   * Verifies that requesting a non-existing product returns HTTP 404 Not Found.
   * 
   * It sends a GET request with a valid API key for a SerialNumber (999999) that
   * has not been created in the database, making sure that the backend handles
   * missing records gracefully instead of returning 500 or and empty 200 OK.
   */

  @Test
  void getProduct_whenMissing_returns404() throws Exception {
    mockMvc.perform(get("/api/product/999999")
        .header("X-API-Key", "test-key"))
        .andExpect(status().isNotFound());
  }

}