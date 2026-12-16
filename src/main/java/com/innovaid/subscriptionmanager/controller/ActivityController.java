package com.innovaid.subscriptionmanager.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.innovaid.subscriptionmanager.model.Activity;
import com.innovaid.subscriptionmanager.model.CreateActivityRequest;
import com.innovaid.subscriptionmanager.repository.ActivityRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final ActivityRepository activityRepository;

    public ActivityController(ActivityRepository activityRepository){
        this.activityRepository = activityRepository;
    }

    // Post activity
    @PostMapping
    public Activity createActivity(@Valid @RequestBody CreateActivityRequest request){
        try {
            return activityRepository.createActivity(request);
        }
        catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This activity has already been registered at this time");
        }
        catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group does not exist (managedBy not found)");
        }
    }
}