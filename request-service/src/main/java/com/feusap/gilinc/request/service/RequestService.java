package com.feusap.gilinc.request.service;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.domain.RequestStatus;
import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.mapper.RequestMapper;
import com.feusap.gilinc.request.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RequestService {
    private final RequestRepository requestRepository;
    private final RequestMapper requestMapper;
    public RequestResponse createRequest(RequestRequest requestrequest){
        Request request = requestMapper.toRequest(requestrequest);
        request.setCreatedAt(Instant.now());
        request.setStatus(RequestStatus.PENDING_VALIDATION);
        Request saved = requestRepository.save(request);
        return requestMapper.toResponse(saved);
    }
}
