package com.finflow.documentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.finflow.documentservice.dto.DocumentDto;
import com.finflow.documentservice.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "Document", description = "KYC document upload and verification")
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/upload")
    public ResponseEntity<DocumentDto.DocumentResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("applicationId") Long applicationId,
            @RequestParam("documentType") String documentType,
            @RequestHeader("Authorization") String authHeader) throws IOException {
        String token = authHeader.substring(7); // removes the bearer from the header
        return ResponseEntity.ok(documentService.uploadDocument(file, applicationId, documentType, token));
    }

    @GetMapping("/my")
    public ResponseEntity<List<DocumentDto.DocumentResponse>> getMyDocuments(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(documentService.getMyDocuments(token));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<DocumentDto.DocumentResponse>> getByApplication(
            @PathVariable("applicationId") Long applicationId) {
        return ResponseEntity.ok(documentService.getDocumentsByApplication(applicationId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDto.DocumentResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(documentService.getDocumentById(id));
    }

    // ── Admin Endpoints ──────────────────────────────────────────────────────

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentDto.DocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @PutMapping("/admin/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DocumentDto.DocumentResponse> verifyDocument(
            @PathVariable("id") Long id,
            @RequestBody DocumentDto.VerifyRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(documentService.verifyDocument(id, request, token));
    }
}
