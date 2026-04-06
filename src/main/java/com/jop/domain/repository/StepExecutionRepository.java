package com.jop.domain.repository;

import com.jop.domain.model.StepExecution;
import com.jop.domain.model.StepExecution.ExecutionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StepExecutionRepository extends JpaRepository<StepExecution, UUID> {

    @Query("SELECT se FROM StepExecution se WHERE se.journeyInstance.id = :instanceId ORDER BY se.createdAt")
    List<StepExecution> findByJourneyInstanceIdOrderByCreatedAt(@Param("instanceId") UUID instanceId);

    @Query("SELECT se FROM StepExecution se WHERE se.journeyInstance.id = :instanceId AND se.status = :status")
    List<StepExecution> findByJourneyInstanceIdAndStatus(@Param("instanceId") UUID instanceId,
                                                         @Param("status") ExecutionStatus status);

    @Query("SELECT se FROM StepExecution se WHERE se.step.id = :stepId")
    List<StepExecution> findByStepId(@Param("stepId") UUID stepId);

    @Query("SELECT AVG(se.durationMs) FROM StepExecution se WHERE se.step.id = :stepId AND se.status = 'COMPLETED'")
    Double getAverageDurationByStepId(@Param("stepId") UUID stepId);

    @Query("SELECT COUNT(se) FROM StepExecution se WHERE se.step.id = :stepId AND se.status = 'FAILED'")
    long countFailedByStepId(@Param("stepId") UUID stepId);
}
