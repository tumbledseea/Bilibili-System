package com.bilibili_review.backbone.repository;

import com.bilibili_review.backbone.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query("SELECT c.ipLocation FROM Comment c GROUP BY c.ipLocation ORDER BY COUNT(c) DESC")
    List<String> findMostActiveCities();
    long count();
      // 按评论内容或作者搜索
    Page<Comment> findByCommentContentContainingOrCommentAuthorContaining(String content, String author, Pageable pageable);

    long countBysentimentCategory(String keywords);
}