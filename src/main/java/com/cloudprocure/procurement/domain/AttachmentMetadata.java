package com.cloudprocure.procurement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "purchase_request_attachments")
public class AttachmentMetadata {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_request_id", nullable = false)
    private PurchaseRequest purchaseRequest;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "object_name", nullable = false, unique = true, length = 700)
    private String objectName;

    @Column(name = "content_type", nullable = false, length = 150)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "uploaded_by", nullable = false, length = 254)
    private String uploadedBy;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    protected AttachmentMetadata() {
    }

    public static AttachmentMetadata create(UUID id, PurchaseRequest request, String originalFileName,
                                            String objectName, String contentType, long sizeBytes,
                                            String uploadedBy, Instant uploadedAt) {
        AttachmentMetadata attachment = new AttachmentMetadata();
        attachment.id = id; attachment.purchaseRequest = request; attachment.originalFileName = originalFileName;
        attachment.objectName = objectName; attachment.contentType = contentType; attachment.sizeBytes = sizeBytes;
        attachment.uploadedBy = uploadedBy; attachment.uploadedAt = uploadedAt;
        return attachment;
    }

    public UUID getId() { return id; }
    public UUID getPurchaseRequestId() { return purchaseRequest.getId(); }
    public String getOriginalFileName() { return originalFileName; }
    public String getObjectName() { return objectName; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getUploadedBy() { return uploadedBy; }
    public Instant getUploadedAt() { return uploadedAt; }
}
