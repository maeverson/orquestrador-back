package com.jop.domain.repository;

import com.jop.domain.model.Journey;
import com.jop.domain.model.Journey.JourneyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JourneyRepository extends JpaRepository<Journey, UUID> {

    Optional<Journey> findByCode(String code);

    List<Journey> findByStatus(JourneyStatus status);

    List<Journey> findByActiveTrue();

    @Query("SELECT j FROM Journey j WHERE j.active = true AND j.status = 'PUBLISHED'")
    List<Journey> findActivePublishedJourneys();

    @Query("SELECT j FROM Journey j WHERE :domain MEMBER OF j.domains")
    List<Journey> findByDomain(@Param("domain") String domain);

    @Query("SELECT j FROM Journey j WHERE :tag MEMBER OF j.tags")
    List<Journey> findByTag(@Param("tag") String tag);

    boolean existsByCode(String code);
}
