package com.example.backend.controller;

import com.example.backend.service.FileUploadService;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {
    private final FileUploadService fileUploadService;
    private final UserRepository userRepository;

    @PostMapping("/profile")
    public ResponseEntity<?> uploadProfile(@RequestParam("image") MultipartFile file, Authentication auth) throws Exception {
        String url = fileUploadService.uploadProfile(file);
        var user = userRepository.findByUsername(auth.getName()).orElseThrow();
        user.setProfileImage(url);
        userRepository.save(user);
        return ResponseEntity.ok(java.util.Map.of("imageUrl", url));
    }

    @GetMapping(value = "/profiles/{filename:.+}")
    public ResponseEntity<Resource> serve(@PathVariable String filename) throws Exception {
        Resource r = fileUploadService.loadAsResource(filename);
        String ct = java.nio.file.Files.probeContentType(java.nio.file.Paths.get(System.getProperty("user.dir")).resolve("uploads/profiles").resolve(filename));
        if (ct == null) ct = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(ct)).body(r);
    }
}
