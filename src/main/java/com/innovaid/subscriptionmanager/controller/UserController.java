package com.innovaid.subscriptionmanager.controller;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.innovaid.subscriptionmanager.model.CreateUserRequest;
import com.innovaid.subscriptionmanager.model.User;
import com.innovaid.subscriptionmanager.repository.UserRepository;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/user")
public class UserController {
    
    private final UserRepository userRepository;

    public UserController(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @PostMapping 
    public User createUser(@Valid @RequestBody CreateUserRequest createUserRequest){
        User user = userRepository.createUser(createUserRequest);
        return user;
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable int id){
        try {
            User user = userRepository.getUser(id);
            return user;
        }
        catch (EmptyResultDataAccessException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find user with this id");
        }
    }

}
