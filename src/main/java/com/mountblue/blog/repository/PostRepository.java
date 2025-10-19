package com.mountblue.blog.repository;

import com.mountblue.blog.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByIsPublishedTrue(Pageable pageable);

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN p.tags t WHERE " +
            "p.isPublished = true AND (" +
            "LOWER(p.title) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "LOWER(p.content) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "LOWER(p.author) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<Post> fullTextSearch(@Param("searchText") String searchText, Pageable pageable);

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN p.tags t WHERE " +
            "p.isPublished = true " +
            "AND (:author IS NULL OR p.author = :author) " +
            "AND (:tagName IS NULL OR t.name = :tagName) " +
            "AND (:startDate IS NULL OR p.publishedAt >= :startDate) " +
            "AND (:endDate IS NULL OR p.publishedAt <= :endDate)")
    Page<Post> findWithFilters(
            @Param("author") String author,
            @Param("tagName") String tagName,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    Page<Post> findByUserEmailAndIsPublishedTrue(String email, Pageable pageable);
}