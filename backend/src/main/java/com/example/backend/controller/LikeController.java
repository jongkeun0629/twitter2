package com.example.backend.controller;

import com.example.backend.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {
    private final LikeService likeService;

    @PostMapping("/{postId}/toggle")
    public ResponseEntity<?> toggle(@PathVariable Long postId, Authentication auth) {
        boolean state = likeService.toggleLike(postId, auth.getName());
        return ResponseEntity.ok(java.util.Map.of("liked", state));
    }

    @GetMapping("/{postId}/is-liked")
    public ResponseEntity<?> isLiked(@PathVariable Long postId, Authentication auth) {
        boolean liked = likeService.isLiked(postId, auth.getName());
        return ResponseEntity.ok(java.util.Map.of("liked", liked));
    }
}
