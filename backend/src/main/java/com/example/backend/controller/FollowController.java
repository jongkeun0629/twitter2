package com.example.backend.controller;

import com.example.backend.dto.UserResponse;
import com.example.backend.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follow")
@RequiredArgsConstructor
public class FollowController {
    private final FollowService followService;

    @PostMapping("/{targetId}/toggle")
    public ResponseEntity<?> toggle(@PathVariable Long targetId, Authentication auth) {
        boolean state = followService.toggleFollow(targetId, auth.getName());
        return ResponseEntity.ok(java.util.Map.of("following", state));
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<UserResponse>> followers(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowers(userId));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<List<UserResponse>> following(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowing(userId));
    }
}
