package com.example.demo.service.impl;

import com.example.demo.dto.request.PostCreateRequest;
import com.example.demo.dto.response.PostResponse;
import com.example.demo.entity.Post;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.PostRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public PostResponse createPost(PostCreateRequest request) {
        log.debug("Creating post with title: {}", request.getTitle());
        
        User user = userRepository.findById(Long.parseLong(request.getUserId()))
                .orElseThrow(() -> new ResourceNotFoundException("User", Long.parseLong(request.getUserId())));

        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .user(user)
                .build();

        Post savedPost = postRepository.save(post);
        log.info("Post created successfully with id: {}", savedPost.getId());
        
        return PostResponse.fromEntity(savedPost);
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        log.debug("Fetching post with id: {}", id);
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));
        return PostResponse.fromEntity(post);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsByUserId(Long userId) {
        log.debug("Fetching posts for user id: {}", userId);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(PostResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> searchPostsByTitle(String title) {
        log.debug("Searching posts with title containing: {}", title);
        return postRepository.findByTitleContaining(title).stream()
                .map(PostResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts() {
        log.debug("Fetching all posts");
        return postRepository.findAll().stream()
                .map(PostResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        log.debug("Deleting post with id: {}", id);
        if (!postRepository.existsById(id)) {
            throw new ResourceNotFoundException("Post", id);
        }
        postRepository.deleteById(id);
        log.info("Post deleted successfully with id: {}", id);
    }
}