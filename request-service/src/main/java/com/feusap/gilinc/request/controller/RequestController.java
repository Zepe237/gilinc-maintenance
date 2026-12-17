package com.feusap.gilinc.request.controller;

import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.service.RequestService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/requests")
public class RequestController {
    private final RequestService requestService;
    @Operation(summary="mention a panne")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Request created"
                    )
            }
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    RequestResponse createRequest(@RequestBody @Valid RequestRequest requestRequest){
        return requestService.createRequest(requestRequest);

    }
    @Operation(summary = "reopen request")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Request reopened"
            )
    })
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/{reference}/reopen")
    RequestResponse reopenRequest(@PathVariable String reference){
        return requestService.reOpenRequest(reference);

    }
}
