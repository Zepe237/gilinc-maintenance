package com.feusap.gilinc.request.service;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.domain.RequestStatus;
import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.exception.MethodArgumentNotValidException;
import com.feusap.gilinc.request.mapper.RequestMapper;
import com.feusap.gilinc.request.repository.RequestRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RequestServiceTest {
    @Mock
    private RequestRepository requestRepository;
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
        System.out.println("Référence générée : " + created.reference());
        assertThat(created.reference()).matches("^DS-\\d+-\\d{6}$");
    }
}
