package com.bilibili_review.backbone.repository;

import com.bilibili_review.backbone.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, Long> {
    // 查找点赞数最高的视频
    Optional<Video> findTopByOrderByLikeCountDesc();
    
    // 按标题或作者名搜索视频
    Page<Video> findByTitleContainingOrAuthorContaining(String title, String author, Pageable pageable);
    
    // 按分类搜索视频
    Page<Video> findByCategoryContaining(String category, Pageable pageable);
    
    // 按标签搜索视频
    Page<Video> findByTagsContaining(String tags, Pageable pageable);
} 