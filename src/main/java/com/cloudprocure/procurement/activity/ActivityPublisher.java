package com.cloudprocure.procurement.activity;

public interface ActivityPublisher {
    void publish(ActivityEvent event);
}
