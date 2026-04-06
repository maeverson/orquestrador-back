package com.jop.domain.repository;

import com.jop.domain.model.DomainEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface DomainEventRepository extends JpaRepository<DomainEvent, UUID> {

    @Query("SELECT e FROM DomainEvent e WHERE e.aggregateId = :aggregateId ORDER BY e.timestamp")
    List<DomainEvent> findByAggregateIdOrderByTimestamp(@Param("aggregateId") UUID aggregateId);

    @Query("SELECT e FROM DomainEvent e WHERE e.correlationId = :correlationId ORDER BY e.timestamp")
    List<DomainEvent> findByCorrelationIdOrderByTimestamp(@Param("correlationId") String correlationId);

    List<DomainEvent> findByEventType(String eventType);

    @Query("SELECT e FROM DomainEvent e WHERE e.published = false AND e.publishAttempts < :maxAttempts")
    List<DomainEvent> findUnpublishedEvents(@Param("maxAttempts") int maxAttempts);

    @Query("SELECT e FROM DomainEvent e WHERE e.timestamp >= :from AND e.timestamp <= :to")
    Page<DomainEvent> findEventsByTimeRange(@Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to,
                                            Pageable pageable);

    @Query("SELECT e FROM DomainEvent e WHERE e.aggregateType = :aggregateType AND e.aggregateId = :aggregateId")
    List<DomainEvent> findEventStream(@Param("aggregateType") String aggregateType,
                                     @Param("aggregateId") UUID aggregateId);
}
