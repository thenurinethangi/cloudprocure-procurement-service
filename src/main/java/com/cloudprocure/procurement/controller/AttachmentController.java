package com.cloudprocure.procurement.controller;

import com.cloudprocure.procurement.dto.AttachmentDownload;
import com.cloudprocure.procurement.dto.AttachmentResponse;
import com.cloudprocure.procurement.service.AttachmentService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/procurement/requests/{requestId}/attachments")
public class AttachmentController {
    private final AttachmentService attachmentService;
    public AttachmentController(AttachmentService attachmentService) { this.attachmentService = attachmentService; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentResponse> upload(@PathVariable UUID requestId,
                                                     @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attachmentService.upload(requestId, file));
    }
    @GetMapping public List<AttachmentResponse> list(@PathVariable UUID requestId) {
        return attachmentService.list(requestId);
    }
    @GetMapping("/{attachmentId}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID requestId, @PathVariable UUID attachmentId) {
        AttachmentDownload download = attachmentService.download(requestId, attachmentId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(download.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(download.filename()).build().toString())
                .body(download.content());
    }
}
