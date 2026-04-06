package com.jop.domain.repository;

import com.jop.domain.model.Step;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StepRepository extends JpaRepository<Step, UUID> {

    @Query("SELECT s FROM Step s WHERE s.journey.id = :journeyId ORDER BY s.executionOrder")
    List<Step> findByJourneyIdOrderByExecutionOrder(@Param("journeyId") UUID journeyId);

    Optional<Step> findByJourneyIdAndCode(UUID journeyId, String code);

    @Query("SELECT s FROM Step s WHERE s.journey.id = :journeyId AND s.parallel = true")
    List<Step> findParallelStepsByJourneyId(@Param("journeyId") UUID journeyId);

    @Query("SELECT s FROM Step s WHERE s.compensationStepId IS NOT NULL")
    List<Step> findStepsWithCompensation();
}
