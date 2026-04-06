package com.jop.domain.repository;

import com.jop.domain.model.Connector;
import com.jop.domain.model.Connector.ConnectorStatus;
import com.jop.domain.model.Connector.ConnectorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConnectorRepository extends JpaRepository<Connector, UUID> {

    Optional<Connector> findByCode(String code);

    List<Connector> findByType(ConnectorType type);

    List<Connector> findByStatus(ConnectorStatus status);

    @Query("SELECT c FROM Connector c WHERE c.active = true AND c.status = 'ACTIVE'")
    List<Connector> findActiveConnectors();

    @Query("SELECT c FROM Connector c WHERE c.tenantId = :tenantId AND c.active = true")
    List<Connector> findByTenantId(@Param("tenantId") String tenantId);

    boolean existsByCode(String code);
}
