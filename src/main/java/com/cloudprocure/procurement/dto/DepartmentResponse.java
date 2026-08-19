package com.cloudprocure.procurement.dto;

import com.cloudprocure.procurement.domain.Department;

import java.util.UUID;

public record DepartmentResponse(UUID id, String code, String name, String description, boolean active) {
    public static DepartmentResponse from(Department department) {
        return new DepartmentResponse(department.getId(), department.getCode(), department.getName(),
                department.getDescription(), department.isActive());
    }
}
