package com.finflow.adminservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AdminDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DecisionRequest {
        @NotBlank
        private String decision; // APPROVED or REJECTED
        private String remarks;
        private BigDecimal approvedAmount;
        private Integer approvedTenureMonths;
        private BigDecimal interestRate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DecisionResponse {
        private Long id;
        private Long applicationId;
        private Long adminId;
        private String adminEmail;
        private String decision;
        private String remarks;
        private BigDecimal approvedAmount;
        private Integer approvedTenureMonths;
        private BigDecimal interestRate;
        private BigDecimal monthlyEmi;
        private LocalDateTime decidedAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReportResponse {
        private long totalApplications;
        private long draftCount;
        private long submittedCount;
        private long docsPendingCount;
        private long docsVerifiedCount;
        private long underReviewCount;
        private long approvedCount;
        private long rejectedCount;
        private long closedCount;
        private long totalDocuments;
        private long pendingDocs;
        private long verifiedDocs;
        private long rejectedDocs;
    }

    // Proxy DTOs for forwarded responses
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApplicationSummary {
        private Long id;
        private String applicantEmail;
        private String firstName;
        private String lastName;
        private String loanType;
        private java.math.BigDecimal loanAmount;
        private String status;
        private LocalDateTime submittedAt;
    }
}
