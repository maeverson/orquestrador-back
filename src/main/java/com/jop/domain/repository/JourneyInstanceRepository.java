package com.jop.domain.repository;

import com.jop.domain.model.JourneyInstance;
import com.jop.domain.model.JourneyInstance.InstanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JourneyInstanceRepository extends JpaRepository<JourneyInstance, UUID> {

    Optional<JourneyInstance> findByCorrelationId(String correlationId);

    List<JourneyInstance> findByStatus(InstanceStatus status);

    Page<JourneyInstance> findByStatus(InstanceStatus status, Pageable pageable);

    List<JourneyInstance> findByBusinessId(String businessId);

    @Query("SELECT ji FROM JourneyInstance ji WHERE ji.journey.id = :journeyId")
    Page<JourneyInstance> findByJourneyId(@Param("journeyId") UUID journeyId, Pageable pageable);

    @Query("SELECT ji FROM JourneyInstance ji WHERE ji.status = :status AND ji.createdAt < :before")
    List<JourneyInstance> findStaleInstances(@Param("status") InstanceStatus status, 
                                             @Param("before") LocalDateTime before);

    @Query("SELECT ji FROM JourneyInstance ji WHERE ji.tenantId = :tenantId AND ji.status IN :statuses")
    Page<JourneyInstance> findByTenantAndStatuses(@Param("tenantId") String tenantId,
                                                   @Param("statuses") List<InstanceStatus> statuses,
                                                   Pageable pageable);

    @Query("SELECT COUNT(ji) FROM JourneyInstance ji WHERE ji.status = :status")
    long countByStatus(@Param("status") InstanceStatus status);

    @Query("SELECT COUNT(ji) FROM JourneyInstance ji WHERE ji.journey.id = :journeyId AND ji.status = 'COMPLETED'")
    long countCompletedByJourney(@Param("journeyId") UUID journeyId);

    @Query("SELECT COUNT(ji) FROM JourneyInstance ji WHERE ji.journey.id = :journeyId AND ji.status = 'FAILED'")
    long countFailedByJourney(@Param("journeyId") UUID journeyId);
}
