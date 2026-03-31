package com.finflow.documentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long applicationId;
    private Long uploadedBy;
    private String uploaderEmail;

    @Column(nullable = false)
    private String documentType; // AADHAAR, PAN, SALARY_SLIP, BANK_STATEMENT, ITR, etc.

    @Column(nullable = false)
    private String originalFileName;      //originalFileName = name uploaded by user

    @Column(nullable = false)
    private String storedFileName;    //storedFileName = name saved on server (generated)

    private String filePath;
    private String contentType;
    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    private String verificationRemarks;
    private Long verifiedBy;
    private LocalDateTime verifiedAt;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist  // before saving the new record
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = DocumentStatus.PENDING;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum DocumentStatus {
        PENDING, VERIFIED, REJECTED
    }
}
