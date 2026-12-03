package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotNull;

public record CreateProductRequest(
    @NotNull Integer serialNumber
){} 
