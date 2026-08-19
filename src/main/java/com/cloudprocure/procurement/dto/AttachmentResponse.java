package com.cloudprocure.procurement.dto;

import com.cloudprocure.procurement.domain.AttachmentMetadata;

import java.time.Instant;
import java.util.UUID;

public record AttachmentResponse(UUID id, UUID purchaseRequestId, String originalFileName, String contentType,
                                 long sizeBytes, String uploadedBy, Instant uploadedAt) {
    public static AttachmentResponse from(AttachmentMetadata attachment) {
        return new AttachmentResponse(attachment.getId(), attachment.getPurchaseRequestId(),
                attachment.getOriginalFileName(), attachment.getContentType(), attachment.getSizeBytes(),
                attachment.getUploadedBy(), attachment.getUploadedAt());
    }
}
