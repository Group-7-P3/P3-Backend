package com.innovaid.subscriptionmanager.model;

import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(
    @NotNull Integer serialNumber,
    @NotNull ProductStatusType status
){}
