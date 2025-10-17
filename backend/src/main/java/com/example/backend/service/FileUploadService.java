package com.example.backend.service;

import com.example.backend.exception.BadRequestException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileUploadService {
    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostConstruct
    public void init() throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
    }

    public String uploadProfile(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new BadRequestException("Empty file");
        String ct = file.getContentType();
        if (ct == null || !ct.startsWith("image/")) throw new BadRequestException("Only images allowed");
        String ext = "";
        String o = file.getOriginalFilename();
        if (o != null && o.contains(".")) ext = o.substring(o.lastIndexOf('.'));
        String stored = UUID.randomUUID().toString() + ext;
        Path target = Paths.get(uploadDir).resolve(stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return "/api/upload/profiles/" + stored;
    }

    public Resource loadAsResource(String filename) throws MalformedURLException {
        Path path = Paths.get(uploadDir).resolve(filename).normalize();
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists()) throw new BadRequestException("File not found");
        return resource;
    }
}
