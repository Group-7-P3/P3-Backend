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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import java.time.OffsetDateTime;

@SpringBootTest(properties = "API_KEY=test-key")
@AutoConfigureMockMvc
@Testcontainers

public class activityIT {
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
  void ensureTestDataExists() {
    jdbcTemplate.update("""
      INSERT INTO "group" ("name") VALUES (?)
      ON CONFLICT ("name") DO NOTHING
      """, "INNOVAID");

    jdbcTemplate.update("""
    INSERT INTO "user" (id, managed_by, created_at, updated_at, archived)
    OVERRIDING SYSTEM VALUE
    VALUES (?, ?, now(), now(), false)
    ON CONFLICT (id) DO NOTHING
    """, 1, "INNOVAID");



  }

  @Test
  void createNewActivity() throws Exception {
    /*Arrange*/
    String time = OffsetDateTime.now().toString();
    String body = """
          { "activity": "test activity",
            "time": "%s",
            "seconds": "3600",
            "managedBy": "INNOVAID"
          }
        """.formatted(time);
      // Act
        mockMvc.perform(post("/api/activity")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        // Assert
        .andExpect(status().isOk());

    Integer count = jdbcTemplate.queryForObject(
    "SELECT count(*) FROM activity WHERE activity = ?", Integer.class, "test activity");
    assertEquals(1, count);
  }

  @Test
  void createNewActivity_withInvalidActivityName() throws Exception {
    /*Arrange*/
    String time = OffsetDateTime.now().toString();
    String body = """
          { "activity": null,
            "time": "%s",
            "seconds": "3600",
            "managedBy": "INNOVAID"
          }
        """.formatted(time);
      // Act
        mockMvc.perform(post("/api/activity")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        // Assert
        .andExpect(status().isBadRequest());
  }
  @Test
  void createNewActivity_withInvalidTime() throws Exception {
    /*Arrange*/
    String time = OffsetDateTime.now().toString();
    String body = """
          { "activity": "test activity",
            "time": null,
            "seconds": "3600",
            "managedBy": "INNOVAID"
          }
        """.formatted(time);
      // Act
        mockMvc.perform(post("/api/activity")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        // Assert
        .andExpect(status().isBadRequest());
  }

  @Test
  void createNewActivity_withInvalidActivityTime() throws Exception {
    /*Arrange*/
    String time = OffsetDateTime.now().toString();
    String body = """
          { "activity": "test activity",
            "time": time,
            "seconds": null,
            "managedBy": "INNOVAID"
          }
        """.formatted(time);
      // Act
        mockMvc.perform(post("/api/activity")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        // Assert
        .andExpect(status().isBadRequest());
  }

    @Test
  void createNewActivity_withInvalidManagedBy() throws Exception {
    /*Arrange*/
    String time = OffsetDateTime.now().toString();
    String body = """
          { "activity": "test activity",
            "time": time,
            "seconds": "3600",
            "managedBy": null
          }
        """.formatted(time);
      // Act
        mockMvc.perform(post("/api/activity")
        .header("X-API-Key", "test-key")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        // Assert
        .andExpect(status().isBadRequest());
  }
}