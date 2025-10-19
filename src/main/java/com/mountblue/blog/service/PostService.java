package com.mountblue.blog.service;

import com.mountblue.blog.DTO.PostDTO;
import com.mountblue.blog.entity.Post;
import com.mountblue.blog.entity.Tag;
import com.mountblue.blog.entity.User;
import com.mountblue.blog.repository.PostRepository;
import com.mountblue.blog.repository.TagRepository;
import com.mountblue.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private UserRepository userRepository;

    public Page<Post> getAllPublishedPosts(int page, int size, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return postRepository.findByIsPublishedTrue(pageable);
    }

    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    public Page<Post> searchPosts(String searchText, int page, int size, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return postRepository.fullTextSearch(searchText, pageable);
    }

    public Page<Post> filterPosts(String author, String tagName, LocalDateTime startDate,
                                  LocalDateTime endDate, int page, int size,
                                  String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return postRepository.findWithFilters(author, tagName, startDate, endDate, pageable);
    }

    @Transactional
    public Post createPost(PostDTO postDTO, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = new Post();
        post.setTitle(postDTO.getTitle());
        post.setExcerpt(postDTO.getExcerpt());
        post.setContent(postDTO.getContent());
        post.setAuthor(postDTO.getAuthor() != null ? postDTO.getAuthor() : user.getName());
        post.setPublishedAt(postDTO.getPublishedAt() != null ? postDTO.getPublishedAt() : LocalDateTime.now());
        post.setIsPublished(postDTO.getIsPublished() != null ? postDTO.getIsPublished() : true);
        post.setUser(user);

        Set<Tag> tags = processTags(postDTO.getTags());
        post.setTags(tags);

        return postRepository.save(post);
    }

    @Transactional
    public Post updatePost(Long id, PostDTO postDTO, String userEmail, boolean isAdmin) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!isAdmin && !post.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized to update this post");
        }

        post.setTitle(postDTO.getTitle());
        post.setExcerpt(postDTO.getExcerpt());
        post.setContent(postDTO.getContent());

        if (isAdmin && postDTO.getAuthor() != null) {
            post.setAuthor(postDTO.getAuthor());
        }

        if (postDTO.getPublishedAt() != null) {
            post.setPublishedAt(postDTO.getPublishedAt());
        }

        if (postDTO.getIsPublished() != null) {
            post.setIsPublished(postDTO.getIsPublished());
        }

        Set<Tag> tags = processTags(postDTO.getTags());
        post.setTags(tags);

        return postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long id, String userEmail, boolean isAdmin) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!isAdmin && !post.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized to delete this post");
        }

        postRepository.deleteById(id);
    }

    private Set<Tag> processTags(Set<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new HashSet<>();
        }

        return tagNames.stream()
                .map(tagName -> {
                    Optional<Tag> existingTag = tagRepository.findByName(tagName.trim());
                    if (existingTag.isPresent()) {
                        return existingTag.get();
                    } else {
                        Tag newTag = new Tag();
                        newTag.setName(tagName.trim());
                        return tagRepository.save(newTag);
                    }
                })
                .collect(Collectors.toSet());
    }

    public Page<Post> getUserPosts(String email, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return postRepository.findByUserEmailAndIsPublishedTrue(email, pageable);
    }
}