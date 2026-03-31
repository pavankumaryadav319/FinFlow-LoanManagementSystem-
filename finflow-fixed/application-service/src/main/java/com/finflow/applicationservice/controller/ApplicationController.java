package com.finflow.applicationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.finflow.applicationservice.dto.ApplicationDto;
import com.finflow.applicationservice.service.LoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Loan Application", description = "Loan application lifecycle management")
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final LoanApplicationService applicationService;

    // ── Applicant Endpoints ──────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApplicationDto.ApplicationResponse> create(
            @Valid @RequestBody ApplicationDto.CreateApplicationRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(applicationService.createApplication(request, token));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApplicationDto.ApplicationResponse> update(
            @PathVariable("id") Long id,
            @RequestBody ApplicationDto.UpdateApplicationRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(applicationService.updateApplication(id, request, token));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApplicationDto.ApplicationResponse> submit(
            @PathVariable("id") Long id,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(applicationService.submitApplication(id, token));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ApplicationDto.ApplicationResponse>> getMyApplications(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(applicationService.getMyApplications(token));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDto.ApplicationResponse> getById(
            @PathVariable("id") Long id,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(applicationService.getApplicationById(id, token));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<ApplicationDto.StatusResponse> getStatus(
            @PathVariable("id") Long id,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(applicationService.getApplicationStatus(id, token));
    }

    // ── Admin Endpoints ──────────────────────────────────────────────────────

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ApplicationDto.ApplicationResponse>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @PutMapping("/admin/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApplicationDto.ApplicationResponse> updateStatus(
            @PathVariable("id") Long id,
            @RequestBody ApplicationDto.StatusUpdateRequest request) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request));
    }
}
