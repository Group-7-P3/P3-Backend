package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotNull;

public record LicenseKeyRequest(
    @NotNull Integer licenseKey
){}
