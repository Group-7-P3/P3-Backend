package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AssignProductRequest (
    @NotBlank String licenseKey,
    @NotNull Integer serialNumber
){}
