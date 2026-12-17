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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RequestServiceTest {
    @Mock
    private RequestRepository requestRepository;
    @Mock
    private  AuditRepository auditRepository;
    @Spy
    private RequestMapper requestMapper = new RequestMapper();
    private RequestRequest aRequestDto() {
        RequestRequest request = new RequestRequest(
                UUID.randomUUID(),
                null,
                UUID.randomUUID(),
                "Le chauffe-eau ne chauffe plus",
                null);

        return request;
    }
    private RequestRequest bRequestDto() {
        RequestRequest request = new RequestRequest(
                UUID.randomUUID(),
                null,
                UUID.randomUUID(),
                "",
                null);
        return request;
    }
    @InjectMocks
    private  RequestService requestService ;
    @Test
    public void shouldReturnRequest(){
        //When
        when(requestRepository.save(any(Request.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RequestResponse created = requestService.createRequest(aRequestDto());
        assertThat(created.status()).isEqualTo(RequestStatus.PENDING_VALIDATION);
    }
    @Test
    public void shouldMakeExceptionWhenDescriptionIsEmpty(){

        assertThrows(MethodArgumentNotValidException.class, ()->{
            requestService.createRequest(bRequestDto());
        });
        verify(requestRepository, never()).save(any(Request.class));
    }
    @Test
    public void shouldVerifyReference(){
        // When
        when(requestRepository.save(any(Request.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RequestResponse created = requestService.createRequest(aRequestDto());
        assertThat(created.reference()).matches("^DS-\\d+-\\d{6}$");
    }

    @Test
    public void shouldCloseCompletedRequestsAndWriteOneAuditPerRequest() {
        // Given: two requests completed more than 48 hours ago
        Instant limit = Instant.parse("2026-12-10T08:00:00Z");

        Request r1 = new Request();
        r1.setId(1L);
        r1.setStatus(RequestStatus.COMPLETED);
        r1.setNotifyAt(limit.minus(Duration.ofHours(50)));

        Request r2 = new Request();
        r2.setId(2L);
        r2.setStatus(RequestStatus.COMPLETED);
        r2.setNotifyAt(limit.minus(Duration.ofHours(60)));

        when(requestRepository.findByStatusAndNotifyAtBefore(RequestStatus.COMPLETED, limit))
                .thenReturn(List.of(r1, r2));

        // When: the service closes the expired requests
        List<RequestResponse> closedRequests = requestService.autoCloseRequest(limit);

        // Then 1: both requests are closed
        assertThat(closedRequests).hasSize(2);
        assertThat(r1.getStatus()).isEqualTo(RequestStatus.CLOSED);
        assertThat(r2.getStatus()).isEqualTo(RequestStatus.CLOSED);

        // Then 2: a single saveAll call, with one audit row per request
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<RequestAudit>> captor = ArgumentCaptor.forClass(List.class);
        verify(auditRepository, times(1)).saveAll(captor.capture());

        List<RequestAudit> audits = captor.getValue();
        assertThat(audits).hasSize(2);
        assertThat(audits)
                .extracting(RequestAudit::getRequestId)
                .containsExactlyInAnyOrder(1L, 2L);
        assertThat(audits)
                .allSatisfy(audit -> {
                    assertThat(audit.getOldStatus()).isEqualTo(RequestStatus.COMPLETED);
                    assertThat(audit.getNewStatus()).isEqualTo(RequestStatus.CLOSED);
                    assertThat(audit.getActor()).isEqualTo("SYSTEM");
                });
    }

    @Test
    public void shouldReopenRequestWithinTheWindowAndWriteAnAudit() {
        // Given: a request completed 24 hours ago
        Request request = new Request();
        request.setId(10L);
        request.setReference("DS-2026-000001");
        request.setStatus(RequestStatus.COMPLETED);
        request.setNotifyAt(Instant.now().minus(Duration.ofHours(24)));

        when(requestRepository.findByReference("DS-2026-000001")).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);

        // When
        RequestResponse response = requestService.reopenRequest("DS-2026-000001");

        // Then: same request, back to validation
        assertThat(response.status()).isEqualTo(RequestStatus.PENDING_VALIDATION);
        assertThat(response.reference()).isEqualTo("DS-2026-000001");
        assertThat(request.getNotifyAt()).isNull();

        ArgumentCaptor<RequestAudit> captor = ArgumentCaptor.forClass(RequestAudit.class);
        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getRequestId()).isEqualTo(10L);
        assertThat(captor.getValue().getOldStatus()).isEqualTo(RequestStatus.COMPLETED);
        assertThat(captor.getValue().getNewStatus()).isEqualTo(RequestStatus.PENDING_VALIDATION);
        assertThat(captor.getValue().getActor()).isEqualTo("TENANT");
    }

    @Test
    public void shouldCloseAndReplaceRequestAfterTheWindow() {
        // Given: a request completed 50 hours ago
        Request request = new Request();
        request.setId(20L);
        request.setReference("DS-2026-000002");
        request.setStatus(RequestStatus.COMPLETED);
        request.setNotifyAt(Instant.now().minus(Duration.ofHours(50)));
        request.setDescription("The heater still does not work");

        when(requestRepository.findByReference("DS-2026-000002")).thenReturn(Optional.of(request));
        when(requestRepository.save(any(Request.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RequestResponse response = requestService.reopenRequest("DS-2026-000002");

        // Then: a new request is created and the old one is closed
        assertThat(response.reference()).isNotEqualTo("DS-2026-000002");
        assertThat(response.status()).isEqualTo(RequestStatus.PENDING_VALIDATION);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.CLOSED);

        ArgumentCaptor<RequestAudit> captor = ArgumentCaptor.forClass(RequestAudit.class);
        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getRequestId()).isEqualTo(20L);
        assertThat(captor.getValue().getOldStatus()).isEqualTo(RequestStatus.COMPLETED);
        assertThat(captor.getValue().getNewStatus()).isEqualTo(RequestStatus.CLOSED);
    }

    @Test
    public void shouldRejectReopenWhenRequestDoesNotExist() {
        when(requestRepository.findByReference("DS-2026-999999")).thenReturn(Optional.empty());

        assertThrows(NotFoundRequestException.class, () -> requestService.reopenRequest("DS-2026-999999"));
        verify(requestRepository, never()).save(any(Request.class));
        verifyNoInteractions(auditRepository);
    }

    @Test
    public void shouldRejectReopenWhenStatusIsNotCompletedOrClosed() {
        // Given: a request still waiting for validation, never notified
        Request request = new Request();
        request.setReference("DS-2026-000003");
        request.setStatus(RequestStatus.PENDING_VALIDATION);

        when(requestRepository.findByReference("DS-2026-000003")).thenReturn(Optional.of(request));

        assertThrows(BadStatustRequestException.class, () -> requestService.reopenRequest("DS-2026-000003"));
        verify(requestRepository, never()).save(any(Request.class));
        verifyNoInteractions(auditRepository);
    }
}
