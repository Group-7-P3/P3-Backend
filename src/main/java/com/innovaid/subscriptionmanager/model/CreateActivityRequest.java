package com.innovaid.subscriptionmanager.model;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateActivityRequest(
    @NotBlank String activity,
    @NotNull OffsetDateTime time,
    @NotNull @PositiveOrZero Integer seconds,
    String managedBy
){}
