package com.feusap.gilinc.request.controller;

import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.service.RequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RequestController {
    private final RequestService requestService;
    @PostMapping
    RequestResponse createRequest(@RequestBody @Valid RequestRequest requestRequest){
        return requestService.createRequest(requestRequest);

    }
}
