package com.cloudprocure.procurement.repository;

import com.cloudprocure.procurement.domain.AttachmentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttachmentRepository extends JpaRepository<AttachmentMetadata, UUID> {
    List<AttachmentMetadata> findAllByPurchaseRequest_IdOrderByUploadedAtDesc(UUID requestId);
    Optional<AttachmentMetadata> findByIdAndPurchaseRequest_Id(UUID id, UUID requestId);
}
