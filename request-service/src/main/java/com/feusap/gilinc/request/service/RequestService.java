package com.feusap.gilinc.request.service;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.domain.RequestAudit;
import com.feusap.gilinc.request.domain.RequestStatus;
import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.exception.MethodArgumentNotValidException;
import com.feusap.gilinc.request.mapper.RequestMapper;
import com.feusap.gilinc.request.repository.AuditRepository;
import com.feusap.gilinc.request.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestService {
    private final RequestRepository requestRepository;
    private final AuditRepository auditRepository;
    private final RequestMapper requestMapper;
    public RequestResponse createRequest(RequestRequest requestrequest){
        if(requestrequest.description().isEmpty()){
            throw new MethodArgumentNotValidException(requestrequest.applianceId());
        }
        Request request = requestMapper.toRequest(requestrequest);
        request.setCreatedAt(Instant.now());
        request.setStatus(RequestStatus.PENDING_VALIDATION);
        long number = requestRepository.nextReferenceNumber();
        request.setReference(String.format("DS-%d-%06d", Year.now().getValue(), number));
        Request saved = requestRepository.save(request);
        return requestMapper.toResponse(saved);
    }
    @Transactional
    public List<RequestResponse> autoCloseRequest(Instant timeToClose){
        List<Request> requestToClose = requestRepository.findByStatusAndNotifyAtBefore(
                RequestStatus.COMPLETED, timeToClose
        );
        List<RequestAudit> audits = new ArrayList<>();
        for (Request request: requestToClose){
            request.close();
            audits.add(RequestAudit.systemClosure(request));
        }
        auditRepository.saveAll(audits);
        auditRepository.saveAll(audits);
        return requestToClose.stream()
                .map(RequestMapper::toResponse)
                .toList();


    }
}
