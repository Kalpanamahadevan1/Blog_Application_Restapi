package com.mountblue.blog.service;

import com.mountblue.blog.DTO.CommentDTO;
import com.mountblue.blog.entity.Comment;
import com.mountblue.blog.entity.Post;
import com.mountblue.blog.repository.CommentRepository;
import com.mountblue.blog.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    public List<Comment> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    public Optional<Comment> getCommentById(Long id) {
        return commentRepository.findById(id);
    }

    @Transactional
    public Comment createComment(CommentDTO commentDTO) {
        Post post = postRepository.findById(commentDTO.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setName(commentDTO.getName());
        comment.setEmail(commentDTO.getEmail());
        comment.setComment(commentDTO.getComment());
        comment.setPost(post);

        return commentRepository.save(comment);
    }

    @Transactional
    public Comment updateComment(Long id, CommentDTO commentDTO, String userEmail, boolean isAdmin) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        Post post = comment.getPost();

        // Only post author or admin can update comments
        if (!isAdmin && !post.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized to update this comment. Only the post author or admin can update comments.");
        }

        // Update comment fields
        comment.setName(commentDTO.getName());
        comment.setEmail(commentDTO.getEmail());
        comment.setComment(commentDTO.getComment());

        return commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Long id, String userEmail, boolean isAdmin) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        Post post = comment.getPost();

        // Only post author or admin can delete comments
        if (!isAdmin && !post.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized to delete this comment. Only the post author or admin can delete comments.");
        }

        commentRepository.deleteById(id);
    }
}
