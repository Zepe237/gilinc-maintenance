package com.feusap.gilinc.request.controller;

import com.feusap.gilinc.request.dto.RequestRequest;
import com.feusap.gilinc.request.dto.RequestResponse;
import com.feusap.gilinc.request.service.RequestService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    @Operation(summary = "Reopen a completed or closed request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request reopened, or closed and replaced by a new one after 48 hours"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request status does not allow reopening")
    })
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/{reference}/reopen")
    RequestResponse reopenRequest(@PathVariable String reference){
        return requestService.reopenRequest(reference);
    }
}
