package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LinkPaymentRequest (
    @NotNull Integer licenseKey,
    @NotBlank String paymentProvider,
    @NotBlank String externalPaymentReference
){}
