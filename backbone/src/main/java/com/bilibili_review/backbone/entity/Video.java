package com.bilibili_review.backbone.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "videos")
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "BIGINT")
    private Long id;

    private String title;
    private String tags;
    private String category;
    private String author;
    private Long authorId;
    private String description;
    private LocalDateTime publishTime;
    private LocalDateTime sendTime;
    private String url;
    private Integer viewCount;
    private Integer danmuCount;
    private Integer commentCount;
    private Integer favoriteCount;
    private Integer likeCount;
    private Long score;
    private String duration;
    private Long aid;
    private String bvid;
} 