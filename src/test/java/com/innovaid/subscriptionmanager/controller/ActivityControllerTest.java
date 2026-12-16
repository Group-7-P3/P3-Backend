package com.innovaid.subscriptionmanager.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.innovaid.subscriptionmanager.model.Activity;
import com.innovaid.subscriptionmanager.model.CreateActivityRequest;
import com.innovaid.subscriptionmanager.repository.ActivityRepository;

@WebMvcTest(ActivityController.class)
@AutoConfigureMockMvc(addFilters = false)
class ActivityControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ActivityRepository activityRepository;

    @Test
    void createActivity_returns200() throws Exception {
        Activity activity = new Activity();
        activity.setActivity("login");
        when(activityRepository.createActivity(any(CreateActivityRequest.class))).thenReturn(activity);

        mockMvc.perform(post("/api/activity")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "activity": "login", "time": "2026-12-16T14:30:00+01:00", "seconds": 30, "managedBy": "INNOVAID" }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.activity").value("login"));
    }

    @Test
    void createActivity_groupNotFound_returns404() throws Exception {
        when(activityRepository.createActivity(any(CreateActivityRequest.class)))
            .thenThrow(new DataIntegrityViolationException("fk"));

        mockMvc.perform(post("/api/activity")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "activity": "login", "time": "2026-12-16T14:30:00+01:00", "seconds": 30, "managedBy": "DOES_NOT_EXIST" }
                """))
            .andExpect(status().isNotFound())
            .andExpect(status().reason("Group does not exist (managedBy not found)"));
    }

    @Test
    void createActivity_duplicate_returns409() throws Exception {
        when(activityRepository.createActivity(any(CreateActivityRequest.class)))
            .thenThrow(new DuplicateKeyException("duplicate"));

        mockMvc.perform(post("/api/activity")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "activity": "login", "time": "2026-12-16T14:30:00+01:00", "seconds": 30 }
                """))
            .andExpect(status().isConflict())
            .andExpect(status().reason("This activity has already been registered at this time"));
    }

    @Test
    void createActivity_missingActivity_returns400() throws Exception {
        mockMvc.perform(post("/api/activity")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "time": "2026-12-16T14:30:00+01:00", "seconds": 30 }
                """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(activityRepository);
    }

    @Test
    void createActivity_missingTime_returns400() throws Exception {
        mockMvc.perform(post("/api/activity")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "activity": "login", "seconds": 30 }
                """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(activityRepository);
    }

    @Test
    void createActivity_negativeSeconds_returns400() throws Exception {
        mockMvc.perform(post("/api/activity")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "activity": "login", "time": "2026-12-16T14:30:00+01:00", "seconds": -5 }
                """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(activityRepository);
    }
}