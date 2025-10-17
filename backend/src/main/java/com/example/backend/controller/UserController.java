package com.example.backend.controller;

import com.example.backend.dto.UserResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getProfile(@PathVariable Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new com.example.backend.exception.ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(UserResponse.from(u));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(@RequestBody UserResponse req, Authentication auth) {
        User u = userRepository.findByUsername(auth.getName()).orElseThrow(() -> new com.example.backend.exception.ResourceNotFoundException("User not found"));
        u.setFullName(req.getFullName());
        u.setUsername(req.getUsername());
        userRepository.save(u);
        return ResponseEntity.ok(UserResponse.from(u));
    }
}
