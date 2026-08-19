package com.cloudprocure.procurement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.cloudprocure.procurement.service.PurchaseRequestService;
import com.cloudprocure.procurement.repository.AttachmentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"debug=false",
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:procurement;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false",
		"management.endpoints.web.exposure.include=health",
		"management.endpoint.health.probes.enabled=true"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProcurementServiceApplicationTests {
	@Autowired private MockMvc mockMvc;
	@Autowired private PurchaseRequestService purchaseRequestService;
	@Autowired private AttachmentRepository attachmentRepository;

	@Test
	void exposesHealthForPlatformChecks() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void listsPurchaseRequestsWithDefaultAndExplicitCreatedAtSorting() throws Exception {
		purchaseRequestService.list(null, null, null, null, null,
				PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "createdAt")));

		mockMvc.perform(get("/api/procurement/requests").param("size", "50"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());

		mockMvc.perform(get("/api/procurement/requests")
						.param("size", "5")
						.param("sort", "createdAt,desc"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
	}

	@Test
	void scopesAttachmentLookupsThroughThePurchaseRequestRelationship() {
		UUID requestId = UUID.randomUUID();
		UUID attachmentId = UUID.randomUUID();
		org.junit.jupiter.api.Assertions.assertTrue(
				attachmentRepository.findAllByPurchaseRequest_IdOrderByUploadedAtDesc(requestId).isEmpty());
		org.junit.jupiter.api.Assertions.assertTrue(
				attachmentRepository.findByIdAndPurchaseRequest_Id(attachmentId, requestId).isEmpty());
	}

}
