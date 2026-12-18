package com.feusap.gilinc.request.service;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.domain.RequestAudit;
import com.feusap.gilinc.request.domain.RequestStatus;
import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.exception.BadStatusRequestException;
import com.feusap.gilinc.request.exception.MethodArgumentNotValidException;
import com.feusap.gilinc.request.exception.NotFoundRequestException;
import com.feusap.gilinc.request.exception.RequestAlreadyReplacedException;
import com.feusap.gilinc.request.mapper.RequestMapper;
import com.feusap.gilinc.request.repository.AuditRepository;
import com.feusap.gilinc.request.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestService {

    /** Time the tenant has, after being notified, to reopen a request instead of opening a new one. */
    private static final Duration REOPEN_WINDOW = Duration.ofHours(48);

    private final RequestRepository requestRepository;
    private final AuditRepository auditRepository;
    private final RequestMapper requestMapper;

    public RequestResponse createRequest(RequestRequest requestRequest){
        if(requestRequest.description().isEmpty()){
            throw new MethodArgumentNotValidException(requestRequest.applianceId());
        }
        Request request = requestMapper.toRequest(requestRequest);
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
        return requestToClose.stream()
                .map(RequestMapper::toResponse)
                .toList();
    }

    /**
     * Reopens a completed or closed request.
     * Within 48 hours of the tenant notification, the same request goes back to validation.
     * After that, the old request is closed and a new one is created with the same details.
     */
    @Transactional
    public RequestResponse reopenRequest(String reference){
        Request request = requestRepository.findByReference(reference)
                .orElseThrow(() -> {
                    log.warn("Reopen rejected: request {} not found", reference);
                    return new NotFoundRequestException(reference);
                });
        if(request.getReplacedBy()!=null){
            log.info("The request {} is replaced by {}", request.getReference(), request.getReplacedBy());
            throw new RequestAlreadyReplacedException(request.getReference(), request.getStatus());
        }

        if (!request.isReopenable()){
            log.warn("Reopen rejected: request {} has status {}, expected COMPLETED or CLOSED",
                    reference, request.getStatus());
            throw new BadStatusRequestException(reference, request.getStatus());
        }

        if (request.isReopenWindowExpired(Instant.now(), REOPEN_WINDOW)){
            return replaceWithNewRequest(request, request.getReference());
        }

        RequestStatus oldStatus = request.getStatus();
        request.reopen();
        Request saved = requestRepository.save(request);
        auditRepository.save(RequestAudit.tenantReopening(saved, oldStatus));
        log.info("Request {} reopened: {} -> {}", reference, oldStatus, saved.getStatus());
        return requestMapper.toResponse(saved);
    }

    private RequestResponse replaceWithNewRequest(Request expired, String newReference){
        RequestStatus oldStatus = expired.getStatus();
        expired.replace(newReference);
        expired.close();

        RequestResponse replacement = createRequest(new RequestRequest(
                expired.getLocationId(),
                expired.getApplianceId(),
                expired.getTenantId(),
                expired.getDescription(),
                expired.getPhotoUrl()
        ));

        if (oldStatus != expired.getStatus()){
            auditRepository.save(RequestAudit.replacementClosure(expired, oldStatus, replacement.reference()));
        }
        log.info("Request {} reopened after the {}-hour window: closed and replaced by request {}",
                expired.getReference(), REOPEN_WINDOW.toHours(), replacement.reference());
        return replacement;
    }
}
