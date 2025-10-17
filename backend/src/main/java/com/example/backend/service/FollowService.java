package com.example.backend.service;

import com.example.backend.dto.UserResponse;
import com.example.backend.entity.Follow;
import com.example.backend.entity.User;
import com.example.backend.exception.BadRequestException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.FollowRepository;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowService {
    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    public boolean toggleFollow(Long targetUserId, String currentUsername) {
        User current = userRepository.findByUsername(currentUsername).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User target = userRepository.findById(targetUserId).orElseThrow(() -> new ResourceNotFoundException("Target not found"));
        if (current.getId().equals(target.getId())) throw new BadRequestException("Cannot follow yourself");
        var existing = followRepository.findByFollowerAndFollowing(current, target);
        if (existing.isPresent()) { followRepository.delete(existing.get()); return false; }
        Follow f = Follow.builder().follower(current).following(target).build();
        followRepository.save(f); return true;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getFollowers(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return followRepository.findByFollowing(user).stream().map(f -> UserResponse.from(f.getFollower())).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getFollowing(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return followRepository.findByFollower(user).stream().map(f -> UserResponse.from(f.getFollowing())).collect(Collectors.toList());
    }
}
