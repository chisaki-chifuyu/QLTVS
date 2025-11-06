package com.example.library.management.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service
public class DatabaseStorageService implements FileStorageService {
    @Override
    public String uploadFile(MultipartFile file) {
        return "db://" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
    }
    @Override
    public byte[] downloadFile(String filename) {
        return new byte[0];
    }
    @Override
    public String deleteFile(String filename) {
        return "File deleted from database";
    }
}
