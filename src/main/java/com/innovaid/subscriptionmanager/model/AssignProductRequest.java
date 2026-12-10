package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotNull;

public record AssignProductRequest (
    @NotNull Integer licenseKey,
    @NotNull Integer serialNumber
){}
