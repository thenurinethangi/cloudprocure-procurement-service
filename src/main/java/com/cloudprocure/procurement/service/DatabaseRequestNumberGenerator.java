package com.cloudprocure.procurement.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class DatabaseRequestNumberGenerator implements RequestNumberGenerator {
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public DatabaseRequestNumberGenerator(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    @Override
    public String next() {
        Long sequence = jdbcTemplate.queryForObject("select nextval('purchase_request_number_seq')", Long.class);
        return "PR-%d-%06d".formatted(LocalDate.now(clock).getYear(), sequence);
    }
}
