package com.cloudprocure.procurement.activity;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Profile("test")
public class InMemoryActivityStore implements ActivityPublisher, ActivityReader {
    private final CopyOnWriteArrayList<ActivityEvent> events = new CopyOnWriteArrayList<>();
    @Override public void publish(ActivityEvent event) { events.add(event); }
    @Override public List<ActivityEvent> readRecent(int limit) {
        return events.reversed().stream().limit(limit).toList();
    }
}
