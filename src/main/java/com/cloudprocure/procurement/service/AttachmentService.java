package com.cloudprocure.procurement.service;

import com.cloudprocure.procurement.activity.ActivityEvent;
import com.cloudprocure.procurement.activity.ActivityPublisher;
import com.cloudprocure.procurement.domain.Actor;
import com.cloudprocure.procurement.domain.AttachmentMetadata;
import com.cloudprocure.procurement.domain.PurchaseRequest;
import com.cloudprocure.procurement.dto.AttachmentDownload;
import com.cloudprocure.procurement.dto.AttachmentResponse;
import com.cloudprocure.procurement.exception.ResourceNotFoundException;
import com.cloudprocure.procurement.repository.AttachmentRepository;
import com.cloudprocure.procurement.repository.PurchaseRequestRepository;
import com.cloudprocure.procurement.storage.FileStorage;
import com.cloudprocure.procurement.storage.FileValidation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AttachmentService {
    private final PurchaseRequestRepository requests; private final AttachmentRepository attachments;
    private final FileStorage storage; private final FileValidation validation; private final ActorProvider actors;
    private final ActivityPublisher activities; private final Clock clock;
    public AttachmentService(PurchaseRequestRepository requests, AttachmentRepository attachments, FileStorage storage,
                             FileValidation validation, ActorProvider actors, ActivityPublisher activities, Clock clock) {
        this.requests = requests; this.attachments = attachments; this.storage = storage; this.validation = validation;
        this.actors = actors; this.activities = activities; this.clock = clock;
    }

    @Transactional
    public AttachmentResponse upload(UUID requestId, MultipartFile file) {
        PurchaseRequest request = requests.findDetailedById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found"));
        String sanitized = validation.validate(file);
        UUID id = UUID.randomUUID();
        String objectName = "procurement/%s/attachments/%s-%s".formatted(requestId, id, sanitized);
        try { storage.store(objectName, file.getBytes(), file.getContentType()); }
        catch (java.io.IOException exception) { throw new IllegalStateException("Could not read uploaded file", exception); }
        Actor actor = actors.currentActor();
        AttachmentMetadata attachment = AttachmentMetadata.create(id, request, file.getOriginalFilename(), objectName,
                file.getContentType(), file.getSize(), actor.email(), clock.instant());
        attachments.save(attachment);
        activities.publish(new ActivityEvent(UUID.randomUUID(), "procurement-service", "ATTACHMENT_UPLOADED",
                "PURCHASE_REQUEST", requestId.toString(), actor.email(), "Purchase request attachment uploaded",
                Map.of("requestNumber", request.getRequestNumber(), "filename", sanitized), clock.instant()));
        return AttachmentResponse.from(attachment);
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> list(UUID requestId) {
        if (!requests.existsById(requestId)) throw new ResourceNotFoundException("Purchase request not found");
        return attachments.findAllByPurchaseRequest_IdOrderByUploadedAtDesc(requestId).stream()
                .map(AttachmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AttachmentDownload download(UUID requestId, UUID attachmentId) {
        AttachmentMetadata attachment = attachments.findByIdAndPurchaseRequest_Id(attachmentId, requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));
        return new AttachmentDownload(attachment.getOriginalFileName(), attachment.getContentType(),
                storage.load(attachment.getObjectName()));
    }
}
