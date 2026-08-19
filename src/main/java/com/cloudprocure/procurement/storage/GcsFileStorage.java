package com.cloudprocure.procurement.storage;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component @Profile({"prod", "gcp"})
public class GcsFileStorage implements FileStorage {
    private final Storage storage;
    private final String bucket;
    public GcsFileStorage(@Value("${cloudprocure.storage.project-id}") String projectId,
                          @Value("${cloudprocure.storage.bucket}") String bucket) {
        this.storage = StorageOptions.newBuilder().setProjectId(projectId).build().getService();
        this.bucket = bucket;
    }
    @Override public void store(String objectName, byte[] content, String contentType) {
        storage.create(BlobInfo.newBuilder(BlobId.of(bucket, objectName)).setContentType(contentType).build(), content);
    }
    @Override public byte[] load(String objectName) { return storage.readAllBytes(bucket, objectName); }
}
