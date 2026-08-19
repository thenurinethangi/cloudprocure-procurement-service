package com.cloudprocure.procurement.storage;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component @Profile("test")
public class InMemoryFileStorage implements FileStorage {
    private final Map<String, byte[]> files = new ConcurrentHashMap<>();
    @Override public void store(String objectName, byte[] content, String contentType) { files.put(objectName, content.clone()); }
    @Override public byte[] load(String objectName) { return files.get(objectName).clone(); }
}
