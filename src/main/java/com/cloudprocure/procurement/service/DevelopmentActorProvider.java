package com.cloudprocure.procurement.service;

import com.cloudprocure.procurement.domain.Actor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@Profile("!prod & !gcp")
public class DevelopmentActorProvider implements ActorProvider {
    private static final Actor DEFAULT_ACTOR = new Actor(
            "Nimal Requester", "nimal.requester@example.com", "REQUESTER");

    @Override
    public Actor currentActor() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return DEFAULT_ACTOR;
        }
        HttpServletRequest request = attributes.getRequest();
        return new Actor(value(request, "X-Actor-Name", DEFAULT_ACTOR.name()),
                value(request, "X-Actor-Email", DEFAULT_ACTOR.email()),
                value(request, "X-Actor-Role", DEFAULT_ACTOR.role()));
    }

    private String value(HttpServletRequest request, String header, String fallback) {
        String value = request.getHeader(header);
        return value == null || value.isBlank() ? fallback : value;
    }
}
