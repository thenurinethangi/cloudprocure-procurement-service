package com.cloudprocure.procurement.repository;

import com.cloudprocure.procurement.domain.PurchaseRequest;
import com.cloudprocure.procurement.domain.PurchaseRequestStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

public final class PurchaseRequestSpecifications {
    private PurchaseRequestSpecifications() {
    }

    public static Specification<PurchaseRequest> status(PurchaseRequestStatus status) {
        return status == null ? Specification.unrestricted()
                : (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<PurchaseRequest> department(UUID departmentId) {
        return departmentId == null ? Specification.unrestricted()
                : (root, query, builder) -> builder.equal(root.get("departmentId"), departmentId);
    }

    public static Specification<PurchaseRequest> createdFrom(Instant from) {
        return from == null ? Specification.unrestricted()
                : (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<PurchaseRequest> createdTo(Instant to) {
        return to == null ? Specification.unrestricted()
                : (root, query, builder) -> builder.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<PurchaseRequest> search(String search) {
        if (search == null || search.isBlank()) {
            return Specification.unrestricted();
        }
        String pattern = "%" + search.trim().toLowerCase() + "%";
        return (root, query, builder) -> builder.or(
                builder.like(builder.lower(root.get("requestNumber")), pattern),
                builder.like(builder.lower(root.get("title")), pattern),
                builder.like(builder.lower(root.get("requesterName")), pattern));
    }
}
