package com.cloudprocure.procurement.controller;

import com.cloudprocure.procurement.activity.ActivityEvent;
import com.cloudprocure.procurement.activity.ActivityReader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/procurement/activity")
public class ActivityController {
    private final ActivityReader activityReader;
    public ActivityController(ActivityReader activityReader) { this.activityReader = activityReader; }

    @GetMapping
    public List<ActivityEvent> recent(@RequestParam(defaultValue = "50") int limit) {
        return activityReader.readRecent(Math.max(1, Math.min(limit, 100)));
    }
}
