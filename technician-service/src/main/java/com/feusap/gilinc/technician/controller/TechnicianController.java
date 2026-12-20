package com.feusap.gilinc.technician.controller;

import com.feusap.gilinc.technician.dto.CreateTechnicianRequest;
import com.feusap.gilinc.technician.dto.TechnicianResponse;
import com.feusap.gilinc.technician.dto.UpdateTechnicianRequest;
import com.feusap.gilinc.technician.service.TechnicianService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/technicians")
@RequiredArgsConstructor
public class TechnicianController {

    private final TechnicianService technicianService;

    @PostMapping
    public ResponseEntity<TechnicianResponse> createTechnician(
            @Valid @RequestBody CreateTechnicianRequest request
    ) {
        TechnicianResponse created = technicianService.createTechnician(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping
    public ResponseEntity<TechnicianResponse> updateTechnician(
            @Valid @RequestBody UpdateTechnicianRequest request
    ) {
        TechnicianResponse updated = technicianService.updateTechnician(request);
        return ResponseEntity.ok(updated);
    }
}
