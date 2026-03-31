package com.finflow.adminservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "decisions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Decision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    private Long adminId;
    private String adminEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DecisionType decision;

    private String remarks;

    // Approved terms (only when decision = APPROVED)
    private BigDecimal approvedAmount;
    private Integer approvedTenureMonths;
    private BigDecimal interestRate;
    private BigDecimal monthlyEmi;

    @Column(updatable = false)
    private LocalDateTime decidedAt;

    @PrePersist
    protected void onCreate() {
        decidedAt = LocalDateTime.now();
    }

    public enum DecisionType {
        APPROVED, REJECTED
    }
}
