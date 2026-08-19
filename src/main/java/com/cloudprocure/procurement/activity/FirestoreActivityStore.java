package com.cloudprocure.procurement.activity;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import com.google.cloud.firestore.Query;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Profile({"prod", "gcp"})
public class FirestoreActivityStore implements ActivityPublisher, ActivityReader {
    private final Firestore firestore;

    public FirestoreActivityStore(@Value("${cloudprocure.activity.project-id}") String projectId,
                                  @Value("${cloudprocure.activity.database-id:(default)}") String databaseId) {
        this.firestore = FirestoreOptions.newBuilder().setProjectId(projectId).setDatabaseId(databaseId)
                .build().getService();
    }

    @Override
    public void publish(ActivityEvent event) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", event.id().toString());
        data.put("service", event.service());
        data.put("eventType", event.eventType());
        data.put("entityType", event.entityType());
        data.put("entityId", event.entityId());
        data.put("actor", event.actor());
        data.put("summary", event.summary());
        data.put("metadata", event.metadata());
        data.put("occurredAt", Timestamp.ofTimeSecondsAndNanos(
                event.occurredAt().getEpochSecond(), event.occurredAt().getNano()));
        try {
            firestore.collection("activity_events").document(event.id().toString()).set(data).get();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not publish the Firestore activity event", exception);
        }
    }

    @Override
    public List<ActivityEvent> readRecent(int limit) {
        try {
            return firestore.collection("activity_events").orderBy("occurredAt", Query.Direction.DESCENDING)
                    .limit(limit).get().get().getDocuments().stream().map(this::event).toList();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not read the Firestore activity stream", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private ActivityEvent event(DocumentSnapshot document) {
        Timestamp timestamp = document.getTimestamp("occurredAt");
        Map<String, Object> metadata = (Map<String, Object>) document.get("metadata");
        return new ActivityEvent(UUID.fromString(document.getString("id")), document.getString("service"),
                document.getString("eventType"), document.getString("entityType"),
                document.getString("entityId"), document.getString("actor"), document.getString("summary"),
                metadata, timestamp.toSqlTimestamp().toInstant());
    }
}
