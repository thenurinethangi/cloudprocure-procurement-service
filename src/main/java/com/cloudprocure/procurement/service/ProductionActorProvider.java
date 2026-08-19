package com.cloudprocure.procurement.service;

import com.cloudprocure.procurement.domain.Actor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.security.Principal;

@Component
@Profile({"prod", "gcp"})
public class ProductionActorProvider implements ActorProvider {
    @Override
    public Actor currentActor() {
        Principal principal = authenticatedPrincipal();
        if (principal != null) {
            return new Actor(principal.getName(), principal.getName(), "AUTHENTICATED");
        }
        return new Actor("CloudProcure Service", "service@cloudprocure.internal", "SERVICE");
    }

    private Principal authenticatedPrincipal() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            HttpServletRequest request = attributes.getRequest();
            return request.getUserPrincipal();
        }
        return null;
    }
}
