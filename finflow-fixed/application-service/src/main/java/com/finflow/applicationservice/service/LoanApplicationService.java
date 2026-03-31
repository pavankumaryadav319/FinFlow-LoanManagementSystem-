package com.finflow.applicationservice.service;

import com.finflow.applicationservice.dto.ApplicationDto;
import com.finflow.applicationservice.entity.LoanApplication;
import com.finflow.applicationservice.repository.LoanApplicationRepository;
import com.finflow.applicationservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoanApplicationService {

    private final LoanApplicationRepository repository;
    private final JwtUtil jwtUtil;

    public ApplicationDto.ApplicationResponse createApplication(ApplicationDto.CreateApplicationRequest req,
                                                                 String token) {
        Long userId = jwtUtil.extractUserId(token);
        String email = jwtUtil.extractEmail(token);

        LoanApplication app = LoanApplication.builder()
                .applicantId(userId)
                .applicantEmail(email)
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .phone(req.getPhone())
                .dateOfBirth(req.getDateOfBirth())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .pincode(req.getPincode())
                .employmentType(req.getEmploymentType())
                .employerName(req.getEmployerName())
                .designation(req.getDesignation())
                .monthlyIncome(req.getMonthlyIncome())
                .workExperienceYears(req.getWorkExperienceYears())
                .loanType(req.getLoanType())
                .loanAmount(req.getLoanAmount())
                .tenureMonths(req.getTenureMonths())
                .loanPurpose(req.getLoanPurpose())
                .status(LoanApplication.ApplicationStatus.DRAFT)
                .build();

        return toResponse(repository.save(app));
    }

    public ApplicationDto.ApplicationResponse updateApplication(Long id,
                                                                 ApplicationDto.UpdateApplicationRequest req,
                                                                 String token) {
        LoanApplication app = getOwnedApplication(id, token);
        if (app.getStatus() != LoanApplication.ApplicationStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT applications can be updated");
        }

        if (req.getFirstName() != null) app.setFirstName(req.getFirstName());
        if (req.getLastName() != null) app.setLastName(req.getLastName());
        if (req.getPhone() != null) app.setPhone(req.getPhone());
        if (req.getDateOfBirth() != null) app.setDateOfBirth(req.getDateOfBirth());
        if (req.getAddress() != null) app.setAddress(req.getAddress());
        if (req.getCity() != null) app.setCity(req.getCity());
        if (req.getState() != null) app.setState(req.getState());
        if (req.getPincode() != null) app.setPincode(req.getPincode());
        if (req.getEmploymentType() != null) app.setEmploymentType(req.getEmploymentType());
        if (req.getEmployerName() != null) app.setEmployerName(req.getEmployerName());
        if (req.getDesignation() != null) app.setDesignation(req.getDesignation());
        if (req.getMonthlyIncome() != null) app.setMonthlyIncome(req.getMonthlyIncome());
        if (req.getWorkExperienceYears() != null) app.setWorkExperienceYears(req.getWorkExperienceYears());
        if (req.getLoanType() != null) app.setLoanType(req.getLoanType());
        if (req.getLoanAmount() != null) app.setLoanAmount(req.getLoanAmount());
        if (req.getTenureMonths() != null) app.setTenureMonths(req.getTenureMonths());
        if (req.getLoanPurpose() != null) app.setLoanPurpose(req.getLoanPurpose());

        return toResponse(repository.save(app));
    }

    public ApplicationDto.ApplicationResponse submitApplication(Long id, String token) {
        LoanApplication app = getOwnedApplication(id, token);
        if (app.getStatus() != LoanApplication.ApplicationStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT applications can be submitted");
        }
        app.setStatus(LoanApplication.ApplicationStatus.SUBMITTED);
        app.setSubmittedAt(LocalDateTime.now());
        return toResponse(repository.save(app));
    }

    public List<ApplicationDto.ApplicationResponse> getMyApplications(String token) {
        Long userId = jwtUtil.extractUserId(token);
        return repository.findByApplicantIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ApplicationDto.ApplicationResponse getApplicationById(Long id, String token) {
        return toResponse(getOwnedApplication(id, token));
    }

    public ApplicationDto.StatusResponse getApplicationStatus(Long id, String token) {
        LoanApplication app = getOwnedApplication(id, token);
        return ApplicationDto.StatusResponse.builder()
                .applicationId(app.getId())
                .status(app.getStatus().name())
                .remarks(app.getRemarks())
                .updatedAt(app.getUpdatedAt())
                .submittedAt(app.getSubmittedAt())
                .build();
    }

    // Admin methods
    public List<ApplicationDto.ApplicationResponse> getAllApplications() {
        return repository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ApplicationDto.ApplicationResponse updateStatus(Long id, ApplicationDto.StatusUpdateRequest req) {
        LoanApplication app = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        app.setStatus(LoanApplication.ApplicationStatus.valueOf(req.getStatus()));
        app.setRemarks(req.getRemarks());
        return toResponse(repository.save(app));
    }

    private LoanApplication getOwnedApplication(Long id, String token) {
        String role = jwtUtil.extractRole(token);
        LoanApplication app = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        if (!"ADMIN".equals(role)) {
            Long userId = jwtUtil.extractUserId(token);
            System.out.println("Checking ownership... App ID: " + app.getId() + " | Applicant ID: " + app.getApplicantId() + " | Token User ID: " + userId);
            if (!app.getApplicantId().equals(userId)) {
                System.out.println("ACCESS DENIED: User " + userId + " tried to access app " + app.getId() + " owned by " + app.getApplicantId());
                throw new RuntimeException("Access denied");
            }
        }
        return app;
    }

    private ApplicationDto.ApplicationResponse toResponse(LoanApplication app) {
        return ApplicationDto.ApplicationResponse.builder()
                .id(app.getId())
                .applicantId(app.getApplicantId())
                .applicantEmail(app.getApplicantEmail())
                .firstName(app.getFirstName())
                .lastName(app.getLastName())
                .phone(app.getPhone())
                .dateOfBirth(app.getDateOfBirth())
                .address(app.getAddress())
                .city(app.getCity())
                .state(app.getState())
                .pincode(app.getPincode())
                .employmentType(app.getEmploymentType())
                .employerName(app.getEmployerName())
                .designation(app.getDesignation())
                .monthlyIncome(app.getMonthlyIncome())
                .workExperienceYears(app.getWorkExperienceYears())
                .loanType(app.getLoanType())
                .loanAmount(app.getLoanAmount())
                .tenureMonths(app.getTenureMonths())
                .loanPurpose(app.getLoanPurpose())
                .status(app.getStatus().name())
                .remarks(app.getRemarks())
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .submittedAt(app.getSubmittedAt())
                .build();
    }
}
