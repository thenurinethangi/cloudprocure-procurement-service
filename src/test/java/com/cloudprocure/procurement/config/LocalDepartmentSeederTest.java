package com.cloudprocure.procurement.config;

import com.cloudprocure.procurement.domain.Department;
import com.cloudprocure.procurement.repository.DepartmentRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LocalDepartmentSeederTest {

    @Test
    void seededDepartmentIdentifiersAreRfcUuidValuesAcceptedByBrowserValidation() throws Exception {
        DepartmentRepository repository = mock(DepartmentRepository.class);
        when(repository.findByCodeIgnoreCase(anyString())).thenReturn(Optional.empty());
        LocalDepartmentSeeder seeder = new LocalDepartmentSeeder(repository,
                Clock.fixed(Instant.parse("2026-08-19T00:00:00Z"), ZoneOffset.UTC));

        seeder.run(new DefaultApplicationArguments());

        ArgumentCaptor<Department> saved = ArgumentCaptor.forClass(Department.class);
        verify(repository, org.mockito.Mockito.times(4)).save(saved.capture());
        assertThat(saved.getAllValues()).allSatisfy(department -> {
            assertThat(department.getId().version()).isEqualTo(4);
            assertThat(department.getId().variant()).isEqualTo(2);
        });
    }
}
