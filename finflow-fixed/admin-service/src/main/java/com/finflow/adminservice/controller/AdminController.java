package com.finflow.adminservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.finflow.adminservice.dto.AdminDto;
import com.finflow.adminservice.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Admin", description = "Loan decisions, reports and admin operations")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/applications/{id}/decision")
    public ResponseEntity<AdminDto.DecisionResponse> makeDecision(
            @PathVariable("id") Long id,
            @Valid @RequestBody AdminDto.DecisionRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(adminService.makeDecision(id, request, token));
    }

    @GetMapping("/applications/{id}/decision")
    public ResponseEntity<AdminDto.DecisionResponse> getDecision(@PathVariable("id") Long id) {
        return ResponseEntity.ok(adminService.getDecisionByApplication(id));
    }

    @GetMapping("/decisions")
    public ResponseEntity<List<AdminDto.DecisionResponse>> getAllDecisions() {
        return ResponseEntity.ok(adminService.getAllDecisions());
    }

    @GetMapping("/reports")
    public ResponseEntity<AdminDto.ReportResponse> getReport(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(adminService.generateReport(token));
    }
}
