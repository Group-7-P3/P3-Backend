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
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest(properties = "API_KEY=test-key")
@AutoConfigureMockMvc
@Testcontainers
public class UserIT {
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
  void withoutApiKey_isRejected() throws Exception {
    mockMvc.perform(get("/api/user/123"))
        .andExpect(status().is4xxClientError());
  }

  @Test
  void getUser_afterCreate_returnsUser() throws Exception {
    String body = """
          { "managedBy": "INNOVAID" }
        """;

    String response = mockMvc.perform(post("/api/user")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    int createdId = objectMapper.readTree(response).get("id").asInt();

    mockMvc.perform(get("/api/user/" + createdId)
        .header("X-API-Key", "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(createdId))
        .andExpect(jsonPath("$.managedBy").value("INNOVAID"));
  }

  @Test
  void getUser_whenMissing_returns404() throws Exception {
    mockMvc.perform(get("/api/user/999999")
        .header("X-API-Key", "test-key"))
        .andExpect(status().isNotFound());
  }
}
