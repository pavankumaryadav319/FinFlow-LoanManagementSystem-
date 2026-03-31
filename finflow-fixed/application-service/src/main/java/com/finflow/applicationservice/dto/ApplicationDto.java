package com.finflow.applicationservice.dto;

import com.finflow.applicationservice.entity.LoanApplication;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ApplicationDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateApplicationRequest {
        // Personal Info
        @NotBlank private String firstName;
        @NotBlank private String lastName;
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
        @NotNull private BigDecimal loanAmount;
        @NotNull private Integer tenureMonths;
        private String loanPurpose;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateApplicationRequest {
        private String firstName;
        private String lastName;
        private String phone;
        private String dateOfBirth;
        private String address;
        private String city;
        private String state;
        private String pincode;
        private String employmentType;
        private String employerName;
        private String designation;
        private BigDecimal monthlyIncome;
        private Integer workExperienceYears;
        private String loanType;
        private BigDecimal loanAmount;
        private Integer tenureMonths;
        private String loanPurpose;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApplicationResponse {
        private Long id;
        private Long applicantId;
        private String applicantEmail;
        private String firstName;
        private String lastName;
        private String phone;
        private String dateOfBirth;
        private String address;
        private String city;
        private String state;
        private String pincode;
        private String employmentType;
        private String employerName;
        private String designation;
        private BigDecimal monthlyIncome;
        private Integer workExperienceYears;
        private String loanType;
        private BigDecimal loanAmount;
        private Integer tenureMonths;
        private String loanPurpose;
        private String status;
        private String remarks;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime submittedAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StatusResponse {
        private Long applicationId;
        private String status;
        private String remarks;
        private LocalDateTime updatedAt;
        private LocalDateTime submittedAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class StatusUpdateRequest {
        @NotBlank private String status;
        private String remarks;
    }
}
