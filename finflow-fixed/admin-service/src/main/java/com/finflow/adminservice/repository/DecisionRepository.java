package com.finflow.adminservice.repository;

import com.finflow.adminservice.entity.Decision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DecisionRepository extends JpaRepository<Decision, Long> {
    Optional<Decision> findByApplicationId(Long applicationId);
    List<Decision> findByAdminId(Long adminId);
    List<Decision> findByDecision(Decision.DecisionType decision);
    long countByDecision(Decision.DecisionType decision);
}
