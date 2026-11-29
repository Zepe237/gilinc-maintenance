package com.feusap.gilinc.request.dto;

import com.feusap.gilinc.request.domain.RequestStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;


public record RequestRequest(
        @NotNull UUID locationId,
        UUID applianceId,
        @NotNull UUID tenantId,
        @NotBlank String description,
        String photoUrl) {}

