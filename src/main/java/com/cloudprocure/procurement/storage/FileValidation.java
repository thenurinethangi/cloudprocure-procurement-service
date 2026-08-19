package com.cloudprocure.procurement.storage;

import com.cloudprocure.procurement.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class FileValidation {
    private static final Set<String> ALLOWED_TYPES = Set.of("application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "text/plain", "text/csv",
            "image/png", "image/jpeg");
    private final long maximumBytes;

    public FileValidation(@Value("${cloudprocure.storage.max-file-size-bytes:10485760}") long maximumBytes) {
        this.maximumBytes = maximumBytes;
    }

    public String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessRuleException("Uploaded file cannot be empty");
        if (file.getSize() > maximumBytes) throw new BusinessRuleException("Uploaded file exceeds the maximum size");
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank() || original.contains("..") || original.contains("/")
                || original.contains("\\")) throw new BusinessRuleException("Uploaded filename is unsafe");
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessRuleException("Uploaded file type is not allowed");
        }
        verifySignature(file, contentType.toLowerCase());
        String sanitized = original.trim().replaceAll("[^A-Za-z0-9._-]", "_").replaceAll("_+", "_");
        return sanitized.length() > 180 ? sanitized.substring(sanitized.length() - 180) : sanitized;
    }

    private void verifySignature(MultipartFile file, String contentType) {
        try {
            byte[] bytes = file.getBytes();
            boolean valid = switch (contentType) {
                case "application/pdf" -> starts(bytes, "%PDF".getBytes(StandardCharsets.US_ASCII));
                case "image/png" -> starts(bytes, new byte[]{(byte) 0x89, 'P', 'N', 'G'});
                case "image/jpeg" -> bytes.length >= 3 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8;
                default -> true;
            };
            if (!valid) throw new BusinessRuleException("Uploaded file content does not match its MIME type");
        } catch (IOException exception) {
            throw new BusinessRuleException("Uploaded file content could not be read");
        }
    }

    private boolean starts(byte[] bytes, byte[] signature) {
        if (bytes.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) if (bytes[i] != signature[i]) return false;
        return true;
    }
}
