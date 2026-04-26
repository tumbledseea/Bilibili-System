package com.bilibili_review.backbone.entity;

import jakarta.persistence.*;
import lombok.Cleanup;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "video_title", nullable = false)
    private String videoTitle;

    @Column(name = "video_tags")
    private String videoTags;

    @Column(name = "video_category")
    private String videoCategory;

    @Column(name = "video_link")
    private String videoLink;

    @Column(name = "comment_author")
    private String commentAuthor;

    @Column(name = "comment_time")
    private LocalDateTime commentTime;

    @Column(name = "ip_location")
    private String ipLocation;

    @Column(name = "like_count")
    private Integer likeCount;

    @Column(name = "comment_content")
    private String commentContent;

    @Column(name= "sentiment")
    private  Double sentiment;

    @Column(name="sentiment_category",length=50)
    private String sentimentCategory;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public void setVideoTitle(String videoTitle) {
        this.videoTitle = videoTitle;
    }

    public String getVideoTags() {
        return videoTags;
    }

    public void setVideoTags(String videoTags) {
        this.videoTags = videoTags;
    }

    public String getVideoCategory() {
        return videoCategory;
    }

    public void setVideoCategory(String videoCategory) {
        this.videoCategory = videoCategory;
    }

    public String getVideoLink() {
        return videoLink;
    }

    public void setVideoLink(String videoLink) {
        this.videoLink = videoLink;
    }

    public String getCommentAuthor() {
        return commentAuthor;
    }

    public void setCommentAuthor(String commentAuthor) {
        this.commentAuthor = commentAuthor;
    }

    public LocalDateTime getCommentTime() {
        return commentTime;
    }

    public void setCommentTime(LocalDateTime commentTime) {
        this.commentTime = commentTime;
    }

    public String getIpLocation() {
        return ipLocation;
    }

    public void setIpLocation(String ipLocation) {
        this.ipLocation = ipLocation;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public String getCommentContent() {
        return commentContent;
    }

    public void setCommentContent(String commentContent) {
        this.commentContent = commentContent;
    }

    public  Double getSentimentScore(){return sentiment;}

    public String getSentimentCategory() {
        return sentimentCategory;
    }
    public void setSentimentCategory(String sentimentCategory) {
        this.sentimentCategory = sentimentCategory;
    }
} 