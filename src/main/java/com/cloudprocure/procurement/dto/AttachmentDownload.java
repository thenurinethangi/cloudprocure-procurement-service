package com.cloudprocure.procurement.dto;

public record AttachmentDownload(String filename, String contentType, byte[] content) {
}
