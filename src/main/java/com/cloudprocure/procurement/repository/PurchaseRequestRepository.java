package com.cloudprocure.procurement.repository;

import com.cloudprocure.procurement.domain.PurchaseRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PurchaseRequestRepository
        extends JpaRepository<PurchaseRequest, UUID>, JpaSpecificationExecutor<PurchaseRequest> {

    @EntityGraph(attributePaths = "items")
    @Query("select request from PurchaseRequest request where request.id = :id")
    Optional<PurchaseRequest> findDetailedById(@Param("id") UUID id);
}
