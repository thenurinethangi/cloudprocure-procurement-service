package com.cloudprocure.procurement.activity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Component
@Profile({"local", "demo"})
@ConditionalOnProperty(name = "cloudprocure.activity.mode", havingValue = "local", matchIfMissing = true)
public class LocalJsonlActivityPublisher implements ActivityPublisher, ActivityReader {
    private final Path activityFile;
    private final ObjectMapper objectMapper;

    public LocalJsonlActivityPublisher(
            @Value("${cloudprocure.activity.file:../../local-dev/data/activity-events.jsonl}") Path activityFile,
            ObjectMapper objectMapper) {
        this.activityFile = activityFile.toAbsolutePath().normalize();
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(ActivityEvent event) {
        try {
            Path parent = activityFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            byte[] json = objectMapper.writeValueAsBytes(event);
            try (FileChannel channel = FileChannel.open(activityFile, StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE, StandardOpenOption.APPEND);
                 FileLock ignored = channel.lock()) {
                channel.write(ByteBuffer.wrap(json));
                channel.write(ByteBuffer.wrap(new byte[]{'\n'}));
                channel.force(true);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not append the local activity event", exception);
        }
    }

    @Override
    public java.util.List<ActivityEvent> readRecent(int limit) {
        if (!Files.exists(activityFile)) return java.util.List.of();
        try (FileChannel channel = FileChannel.open(activityFile, StandardOpenOption.READ);
             FileLock ignored = channel.lock(0, Long.MAX_VALUE, true)) {
            java.util.List<String> lines = Files.readAllLines(activityFile);
            java.util.List<ActivityEvent> events = new java.util.ArrayList<>();
            for (int index = lines.size() - 1; index >= 0 && events.size() < limit; index--) {
                String line = lines.get(index);
                if (!line.isBlank()) events.add(objectMapper.readValue(line, ActivityEvent.class));
            }
            return java.util.List.copyOf(events);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the local activity stream", exception);
        }
    }
}
