package com.innovaid.subscriptionmanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.internal.matchers.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.innovaid.subscriptionmanager.model.CreateUserRequest;
import com.innovaid.subscriptionmanager.model.Product;
import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.model.User;
import com.innovaid.subscriptionmanager.repository.SubscriptionRepository;
import com.innovaid.subscriptionmanager.repository.UserRepository;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {
    
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserRepository userRepository;

    // Get user test;

    @Test 
    void getUser_returns200() throws Exception {
        User user = new User();
        user.setId(1);

        when(userRepository.getUser(1)).thenReturn(user);

        mockMvc.perform(get("/api/user/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getUser_returns404() throws Exception {
        when(userRepository.getUser(1)).thenThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(get("/api/user/1"))
            .andExpect(status().isNotFound());
    }

    // Create user test;

    @Test
    void createUser_returns200() throws Exception {
        User user = new User();
        user.setId(1);

        when(userRepository.createUser(any(CreateUserRequest.class))).thenReturn(user);

        mockMvc.perform(post("/api/user")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "managedBy": "INNOVAID" }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createUser_returns404() throws Exception {
        when(userRepository.createUser(any(CreateUserRequest.class))).thenThrow(new DataIntegrityViolationException("group not found"));

        mockMvc.perform(post("/api/user")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "managedBy": "DOES_NOT_EXIST" }
                """))
            .andExpect(status().isNotFound())
            .andExpect(status().reason("Group name does not exist in database"));
    }

    // Get groups test;

    @Test
    void getGroups_returns200() throws Exception {
        when(userRepository.getGroups()).thenReturn(List.of("INNOVAID", "PARTNER"));

        mockMvc.perform(get("/api/user/groups"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0]").value("INNOVAID"));
    }
}
