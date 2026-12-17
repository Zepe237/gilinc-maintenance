package com.feusap.gilinc.request.service;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.domain.RequestAudit;
import com.feusap.gilinc.request.domain.RequestStatus;
import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.exception.BadStatustRequestException;
import com.feusap.gilinc.request.exception.MethodArgumentNotValidException;
import com.feusap.gilinc.request.exception.NotFoundRequestException;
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
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestService {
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
    @Transactional
    public RequestResponse reOpenRequest(String reference){
        Optional<Request> existingRequest = requestRepository.findByReference(reference);
        if (existingRequest.isEmpty()){
            log.info("la demande {} n'a pas été trouvée" ,reference);
            throw new NotFoundRequestException(reference);
        }
        Request request = existingRequest.get();
        // Avant (donne -50h) :
// if (Duration.between(Instant.now(), request.getNotifyAt()).compareTo(Duration.ofHours(48)) >= 0)

// Après (donne +50h) :
        if (request.getNotifyAt()!=null && Duration.between(request.getNotifyAt(), Instant.now()).compareTo(Duration.ofHours(48)) >= 0){
            RequestRequest requestToCreate = new RequestRequest(
                    request.getLocationId(),
                    request.getApplianceId(),
                    request.getTenantId(),
                    request.getDescription(),
                    request.getPhotoUrl()
            );
            log.info("la demande est maintenant cloturé et une nouvelle à été crée");
            request.setStatus(RequestStatus.CLOSED);
            RequestAudit audit = new RequestAudit(
                    request.getId(),
                    request.getStatus(),
                    RequestStatus.PENDING_VALIDATION,
                    "Locataire",
                    "Create a new request because of to late request comment by Locataire"
                    );
            auditRepository.save(audit);
            return this.createRequest(requestToCreate);
        }
        if(RequestStatus.COMPLETED.equals(request.getStatus()) || RequestStatus.CLOSED.equals(request.getStatus())){
            log.info("la demande repasse au statut " + RequestStatus.PENDING_VALIDATION );
            request.setNotifyAt(null);
            request.setStatus(RequestStatus.PENDING_VALIDATION);

            Request updated = requestRepository.save(request);
            return requestMapper.toResponse(updated);
        }
        else {
            throw new BadStatustRequestException(request.getReference(), request.getStatus());
        }

    }
}
