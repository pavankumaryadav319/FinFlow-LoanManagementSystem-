package com.finflow.documentservice.dto;

import lombok.*;
import java.time.LocalDateTime;

public class DocumentDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DocumentResponse {
        private Long id;
        private Long applicationId;
        private Long uploadedBy;
        private String uploaderEmail;
        private String documentType;
        private String originalFileName;
        private String contentType;
        private Long fileSize;
        private String status;
        private String verificationRemarks;
        private Long verifiedBy;
        private LocalDateTime verifiedAt;
        private LocalDateTime createdAt;
    }

// this is used when the admin used to verify the doccumets
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class VerifyRequest {
        private String status;        // it showes weather it is verified or not
        private String remarks;     // and also remarks to the user
    }
}

// inisde this we have totally two classes
//1️ DocumentResponse → What you send to the frontend
//2️ VerifyRequest → What admin sends when verifying a document
