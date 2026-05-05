package com.example.demo.service;

import com.example.demo.dto.request.PostCreateRequest;
import com.example.demo.dto.response.PostResponse;

import java.util.List;

public interface PostService {

    PostResponse createPost(PostCreateRequest request);

    PostResponse getPostById(Long id);

    List<PostResponse> getPostsByUserId(Long userId);

    List<PostResponse> searchPostsByTitle(String title);

    List<PostResponse> getAllPosts();

    void deletePost(Long id);
}