package com.cloudprocure.procurement.domain;

import com.cloudprocure.procurement.exception.BusinessRuleException;

public record Actor(String name, String email, String role) {
    public Actor {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Actor name is required");
        }
        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("Actor email is required");
        }
        name = name.trim();
        email = email.trim().toLowerCase();
        role = role == null ? "" : role.trim();
    }
}
