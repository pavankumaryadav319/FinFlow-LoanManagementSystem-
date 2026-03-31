package com.finflow.adminservice.service;

import com.finflow.adminservice.dto.AdminDto;
import com.finflow.adminservice.entity.Decision;
import com.finflow.adminservice.repository.DecisionRepository;
import com.finflow.adminservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final DecisionRepository decisionRepository;
    private final JwtUtil jwtUtil;

    private final @Qualifier("applicationWebClient") WebClient applicationWebClient;
    private final @Qualifier("documentWebClient") WebClient documentWebClient;
    private final @Qualifier("authWebClient") WebClient authWebClient;

    public AdminDto.DecisionResponse makeDecision(Long applicationId,
                                                  AdminDto.DecisionRequest request,
                                                  String token) {

        Long adminId = jwtUtil.extractUserId(token);
        String adminEmail = jwtUtil.extractEmail(token);

        // Check duplicate decision
        if (decisionRepository.findByApplicationId(applicationId).isPresent()) {
            throw new RuntimeException("Decision already exists for application: " + applicationId);
        }

        Decision.DecisionType decisionType = Decision.DecisionType.valueOf(request.getDecision());

        BigDecimal emi = null;
        if (decisionType == Decision.DecisionType.APPROVED &&
                request.getApprovedAmount() != null &&
                request.getInterestRate() != null &&
                request.getApprovedTenureMonths() != null) {

            emi = calculateEmi(
                    request.getApprovedAmount(),
                    request.getInterestRate(),
                    request.getApprovedTenureMonths()
            );
        }

        Decision decision = Decision.builder()
                .applicationId(applicationId)
                .adminId(adminId)
                .adminEmail(adminEmail)
                .decision(decisionType)
                .remarks(request.getRemarks())
                .approvedAmount(request.getApprovedAmount())
                .approvedTenureMonths(request.getApprovedTenureMonths())
                .interestRate(request.getInterestRate())
                .monthlyEmi(emi)
                .build();

        decision = decisionRepository.save(decision);

        // Update application status
        try {
            String newStatus = decisionType == Decision.DecisionType.APPROVED ? "APPROVED" : "REJECTED";

            applicationWebClient.put()
                    .uri("/api/applications/admin/{id}/status", applicationId)
                    .header("Authorization", "Bearer " + token)
                    .bodyValue(Map.of(
                            "status", newStatus,
                            "remarks", request.getRemarks() != null ? request.getRemarks() : ""
                    ))
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

        } catch (Exception e) {
            log.warn("Could not update application status: {}", e.getMessage());
        }

        return toResponse(decision);
    }

    public AdminDto.DecisionResponse getDecisionByApplication(Long applicationId) {
        Decision decision = decisionRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> new RuntimeException("No decision found for application: " + applicationId));

        return toResponse(decision);
    }

    public List<AdminDto.DecisionResponse> getAllDecisions() {
        return decisionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AdminDto.ReportResponse generateReport(String token) {

        long approved = decisionRepository.countByDecision(Decision.DecisionType.APPROVED);
        long rejected = decisionRepository.countByDecision(Decision.DecisionType.REJECTED);

        long totalApps = 0, submitted = 0, docsPending = 0, docsVerified = 0,
                underReview = 0, closed = 0,
                totalDocs = 0, pendingDocs = 0, verifiedDocs = 0, rejectedDocs = 0;

        // Fetch application stats
        try {
            List<?> apps = applicationWebClient.get()
                    .uri("/api/applications/admin/all")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .collectList()
                    .block();

            if (apps != null) {
                totalApps = apps.size();

                for (Object a : apps) {
                    Map<?, ?> app = (Map<?, ?>) a;
                    String status = String.valueOf(app.get("status"));

                    switch (status) {
                        case "SUBMITTED" -> submitted++;
                        case "DOCS_PENDING" -> docsPending++;
                        case "DOCS_VERIFIED" -> docsVerified++;
                        case "UNDER_REVIEW" -> underReview++;
                        case "CLOSED" -> closed++;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch application stats: {}", e.getMessage());
        }

        // Fetch document stats
        try {
            List<?> docs = documentWebClient.get()
                    .uri("/api/documents/admin/all")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .collectList()
                    .block();

            if (docs != null) {
                totalDocs = docs.size();

                for (Object d : docs) {
                    Map<?, ?> doc = (Map<?, ?>) d;
                    String status = String.valueOf(doc.get("status"));

                    switch (status) {
                        case "PENDING" -> pendingDocs++;
                        case "VERIFIED" -> verifiedDocs++;
                        case "REJECTED" -> rejectedDocs++;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch document stats: {}", e.getMessage());
        }

        return AdminDto.ReportResponse.builder()
                .totalApplications(totalApps)
                .draftCount(totalApps - submitted - docsPending - docsVerified - underReview - approved - rejected - closed)
                .submittedCount(submitted)
                .docsPendingCount(docsPending)
                .docsVerifiedCount(docsVerified)
                .underReviewCount(underReview)
                .approvedCount(approved)
                .rejectedCount(rejected)
                .closedCount(closed)
                .totalDocuments(totalDocs)
                .pendingDocs(pendingDocs)
                .verifiedDocs(verifiedDocs)
                .rejectedDocs(rejectedDocs)
                .build();
    }

    private BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRate, int months) {
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusR.pow(months);
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(power);
        BigDecimal denominator = power.subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private AdminDto.DecisionResponse toResponse(Decision d) {
        return AdminDto.DecisionResponse.builder()
                .id(d.getId())
                .applicationId(d.getApplicationId())
                .adminId(d.getAdminId())
                .adminEmail(d.getAdminEmail())
                .decision(d.getDecision().name())
                .remarks(d.getRemarks())
                .approvedAmount(d.getApprovedAmount())
                .approvedTenureMonths(d.getApprovedTenureMonths())
                .interestRate(d.getInterestRate())
                .monthlyEmi(d.getMonthlyEmi())
                .decidedAt(d.getDecidedAt())
                .build();
    }
}