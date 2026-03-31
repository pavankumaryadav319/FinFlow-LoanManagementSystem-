package com.finflow.documentservice.service;

import com.finflow.documentservice.dto.DocumentDto;
import com.finflow.documentservice.entity.Document;
import com.finflow.documentservice.messaging.DocumentEventPublisher;
import com.finflow.documentservice.repository.DocumentRepository;
import com.finflow.documentservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final JwtUtil jwtUtil;
    private final DocumentEventPublisher eventPublisher;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public DocumentDto.DocumentResponse uploadDocument(MultipartFile file,
                                                        Long applicationId,
                                                        String documentType,
                                                        String token) throws IOException {
        Long userId = jwtUtil.extractUserId(token);
        String email = jwtUtil.extractEmail(token);

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);
        String storedFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        Document document = Document.builder()
                .applicationId(applicationId).uploadedBy(userId).uploaderEmail(email)
                .documentType(documentType).originalFileName(file.getOriginalFilename())
                .storedFileName(storedFileName).filePath(filePath.toString())
                .contentType(file.getContentType()).fileSize(file.getSize())
                .status(Document.DocumentStatus.PENDING).build();

        Document saved = documentRepository.save(document);

        // Publish RabbitMQ event after saving
        try {
            eventPublisher.publishDocumentUploaded(saved.getId(), applicationId, documentType, email);
        } catch (Exception e) {
            log.warn("Could not publish document uploaded event: {}", e.getMessage());
        }
        return toResponse(saved);
    }

    public List<DocumentDto.DocumentResponse> getDocumentsByApplication(Long applicationId) {
        return documentRepository.findByApplicationId(applicationId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<DocumentDto.DocumentResponse> getMyDocuments(String token) {
        Long userId = jwtUtil.extractUserId(token);
        return documentRepository.findByUploadedBy(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public DocumentDto.DocumentResponse verifyDocument(Long id, DocumentDto.VerifyRequest request, String token) {
        Long adminId = jwtUtil.extractUserId(token);
        String adminEmail = jwtUtil.extractEmail(token);
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        document.setStatus(Document.DocumentStatus.valueOf(request.getStatus()));
        document.setVerificationRemarks(request.getRemarks());
        document.setVerifiedBy(adminId);
        document.setVerifiedAt(LocalDateTime.now());
        Document saved = documentRepository.save(document);

        // Publish RabbitMQ event after verification
        try {
            eventPublisher.publishDocumentVerified(saved.getId(), saved.getApplicationId(), request.getStatus(), adminEmail);
        } catch (Exception e) {
            log.warn("Could not publish document verified event: {}", e.getMessage());
        }
        return toResponse(saved);
    }

    public List<DocumentDto.DocumentResponse> getAllDocuments() {
        return documentRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public DocumentDto.DocumentResponse getDocumentById(Long id) {
        return toResponse(documentRepository.findById(id).orElseThrow(() -> new RuntimeException("Document not found")));
    }

    private DocumentDto.DocumentResponse toResponse(Document doc) {
        return DocumentDto.DocumentResponse.builder()
                .id(doc.getId()).applicationId(doc.getApplicationId())
                .uploadedBy(doc.getUploadedBy()).uploaderEmail(doc.getUploaderEmail())
                .documentType(doc.getDocumentType()).originalFileName(doc.getOriginalFileName())
                .contentType(doc.getContentType()).fileSize(doc.getFileSize())
                .status(doc.getStatus().name()).verificationRemarks(doc.getVerificationRemarks())
                .verifiedBy(doc.getVerifiedBy()).verifiedAt(doc.getVerifiedAt())
                .createdAt(doc.getCreatedAt()).build();
    }
}
