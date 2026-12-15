package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LicenseKeyRequest(
    @NotBlank String licenseKey
){}
