package com.feusap.gilinc.request.mapper;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import org.springframework.stereotype.Component;

@Component
public class RequestMapper {

    public Request toRequest(RequestRequest dto) {
        Request request = new Request();
        request.setTenantId(dto.tenantId());
        request.setLocationId(dto.locationId());
        request.setApplianceId(dto.applianceId());
        request.setDescription(dto.description());
        request.setPhotoUrl(dto.photoUrl());
        return request;
    }

    public static RequestResponse toResponse(Request request) {
        return new RequestResponse(
                request.getId(), request.getReference(),
                request.getLocationId(), request.getApplianceId(),
                request.getDescription(), request.getPhotoUrl(),
                request.getStatus(), request.getCreatedAt());
    }
}

