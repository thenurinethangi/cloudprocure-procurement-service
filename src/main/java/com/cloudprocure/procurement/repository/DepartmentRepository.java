package com.cloudprocure.procurement.repository;

import com.cloudprocure.procurement.domain.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;
import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    Optional<Department> findByCodeIgnoreCase(String code);

    List<Department> findAllByActiveTrueOrderByNameAsc();
}
