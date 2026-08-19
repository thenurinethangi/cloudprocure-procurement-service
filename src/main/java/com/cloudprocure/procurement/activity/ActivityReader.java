package com.cloudprocure.procurement.activity;

import java.util.List;

public interface ActivityReader {
    List<ActivityEvent> readRecent(int limit);
}
