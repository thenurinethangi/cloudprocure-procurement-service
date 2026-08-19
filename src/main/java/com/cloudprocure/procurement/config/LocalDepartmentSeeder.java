package com.cloudprocure.procurement.config;

import com.cloudprocure.procurement.domain.Department;
import com.cloudprocure.procurement.repository.DepartmentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Component
@Profile("local")
public class LocalDepartmentSeeder implements ApplicationRunner {
    private final DepartmentRepository repository;
    private final Clock clock;

    public LocalDepartmentSeeder(DepartmentRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<SeedDepartment> seeds = List.of(
                new SeedDepartment("11111111-1111-4111-8111-111111111111", "IT", "Information Technology"),
                new SeedDepartment("22222222-2222-4222-8222-222222222222", "FIN", "Finance"),
                new SeedDepartment("33333333-3333-4333-8333-333333333333", "OPS", "Operations"),
                new SeedDepartment("44444444-4444-4444-8444-444444444444", "HR", "Human Resources"));
        for (SeedDepartment seed : seeds) {
            if (repository.findByCodeIgnoreCase(seed.code()).isEmpty()) {
                repository.save(Department.create(UUID.fromString(seed.id()), seed.code(), seed.name(),
                        "Active procurement department", true, clock.instant()));
            }
        }
    }

    private record SeedDepartment(String id, String code, String name) {
    }
}
