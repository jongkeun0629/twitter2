package com.example.backend.service;

import com.example.backend.dto.PostRequest;
import com.example.backend.dto.PostResponse;
import com.example.backend.entity.Post;
import com.example.backend.entity.User;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.exception.UnauthorizedException;
import com.example.backend.repository.PostRepository;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostResponse createPost(PostRequest request, String username) {
        User author = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Post p = Post.builder().content(request.getContent()).author(author).build();
        Post saved = postRepository.save(p);
        return PostResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getPosts(Pageable pageable) {
        return postRepository.findAll(pageable).map(PostResponse::from);
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long id) {
        Post p = postRepository.findByIdWithAuthorAndLikes(id).orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        return PostResponse.from(p);
    }

    public PostResponse updatePost(Long id, PostRequest req, String username) {
        Post p = postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        if (!p.getAuthor().getUsername().equals(username)) throw new UnauthorizedException("No permission");
        p.setContent(req.getContent());
        return PostResponse.from(postRepository.save(p));
    }

    public void deletePost(Long id, String username) {
        Post p = postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        if (!p.getAuthor().getUsername().equals(username)) throw new UnauthorizedException("No permission");
        postRepository.delete(p);
    }
}
