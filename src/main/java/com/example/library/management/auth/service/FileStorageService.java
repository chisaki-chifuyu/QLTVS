package com.example.library.management.auth.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String uploadFile(MultipartFile file);
    byte[] downloadFile(String filename);
    String deleteFile(String filename);
}