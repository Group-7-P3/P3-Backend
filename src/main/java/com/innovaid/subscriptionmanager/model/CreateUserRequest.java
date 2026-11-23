package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotNull;

public record CreateUserRequest (
    @NotNull Integer customerId
){}
