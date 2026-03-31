package com.finflow.applicationservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long applicantId;
    private String applicantEmail;

    // Personal Info
    private String firstName;
    private String lastName;
    private String phone;
    private String dateOfBirth;
    private String address;
    private String city;
    private String state;
    private String pincode;

    // Employment Info
    private String employmentType;
    private String employerName;
    private String designation;
    private BigDecimal monthlyIncome;
    private Integer workExperienceYears;

    // Loan Details
    private String loanType;
    private BigDecimal loanAmount;
    private Integer tenureMonths;
    private String loanPurpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    private String remarks;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime submittedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = ApplicationStatus.DRAFT;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ApplicationStatus {
        DRAFT, SUBMITTED, DOCS_PENDING, DOCS_VERIFIED, UNDER_REVIEW, APPROVED, REJECTED, CLOSED
    }
}
