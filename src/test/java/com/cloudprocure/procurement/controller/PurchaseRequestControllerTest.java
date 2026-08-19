package com.cloudprocure.procurement.controller;

import com.cloudprocure.procurement.exception.GlobalExceptionHandler;
import com.cloudprocure.procurement.exception.ResourceNotFoundException;
import com.cloudprocure.procurement.service.PurchaseRequestService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PurchaseRequestControllerTest {

    private PurchaseRequestService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(PurchaseRequestService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PurchaseRequestController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(new SpringValidatorAdapter(
                        Validation.buildDefaultValidatorFactory().getValidator()))
                .build();
    }

    @Test
    void createReturnsValidationProblemForBlankTitle() throws Exception {
        String body = """
                {
                  "title": " ",
                  "businessJustification": "Replace unsupported devices",
                  "departmentId": "c38dc63e-61d8-40c0-b929-e95a0e281dbe",
                  "costCenterCode": "CC-IT-001",
                  "currency": "LKR",
                  "neededByDate": "2027-01-31"
                }
                """;

        mockMvc.perform(post("/api/procurement/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Request-ID", "test-request-id")
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.requestId").value("test-request-id"));
    }

    @Test
    void getReturnsNotFoundProblemWithoutLeakingImplementationDetails() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenThrow(new ResourceNotFoundException("Purchase request not found"));

        mockMvc.perform(get("/api/procurement/requests/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("application/problem+json")))
                .andExpect(jsonPath("$.detail").value("Purchase request not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void submitRouteDelegatesToWorkflowService() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(post("/api/procurement/requests/{id}/submit", id))
                .andExpect(status().isOk());

        verify(service).submit(id);
    }

    @Test
    void rejectRequiresAReason() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(post("/api/procurement/requests/{id}/reject", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.reason").exists());
    }
}
