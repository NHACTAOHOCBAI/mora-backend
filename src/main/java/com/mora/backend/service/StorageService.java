package com.mora.backend.service;

public interface StorageService {
    String uploadFile(String key, byte[] content, String contentType);
    byte[] downloadFile(String storageUrl);
    void deleteFile(String key);
}
