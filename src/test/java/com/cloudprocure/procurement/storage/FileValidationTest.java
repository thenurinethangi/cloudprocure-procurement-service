package com.cloudprocure.procurement.storage;

import com.cloudprocure.procurement.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileValidationTest {
    private final FileValidation validation = new FileValidation(1024);

    @Test
    void sanitizesAValidFilename() {
        MockMultipartFile file = new MockMultipartFile("file", "supplier quote 01.pdf",
                "application/pdf", "%PDF-1.7 sample".getBytes());
        assertThat(validation.validate(file)).isEqualTo("supplier_quote_01.pdf");
    }

    @Test
    void rejectsTraversalAndEmptyFiles() {
        assertThatThrownBy(() -> validation.validate(new MockMultipartFile(
                "file", "../secret.txt", "text/plain", "x".getBytes())))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("filename");
        assertThatThrownBy(() -> validation.validate(new MockMultipartFile(
                "file", "empty.pdf", "application/pdf", new byte[0])))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("empty");
    }

    @Test
    void rejectsObviousMimeMismatch() {
        assertThatThrownBy(() -> validation.validate(new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "not a pdf".getBytes())))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("content");
    }
}
