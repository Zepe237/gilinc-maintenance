package com.feusap.gilinc.request.dto;

import com.feusap.gilinc.request.domain.RequestStatus;

import java.time.Instant;
import java.util.UUID;

public record RequestResponse(
        Long id, String reference, UUID locationId, UUID applianceId,
        String description, String photoUrl,
        RequestStatus status, Instant createdAt) {}