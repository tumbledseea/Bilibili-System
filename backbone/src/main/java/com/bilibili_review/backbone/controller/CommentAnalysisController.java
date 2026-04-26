package com.bilibili_review.backbone.controller;

import com.bilibili_review.backbone.service.CommentAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comment-analysis")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class CommentAnalysisController {
    @Autowired
    private CommentAnalysisService commentAnalysisService;

    @GetMapping("/analysis")
    public Map<String, Object> getCommentAnalysis() {
        return commentAnalysisService.getCommentAnalysis();
    }
    
    @GetMapping("/comments")
    public Map<String, Object> getCommentList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "commentTime,desc") String sort) {
        return commentAnalysisService.getCommentPage(page, size, keyword, sort);
    }
    @GetMapping("/commentTime")
    public List<Map<String, Object>> getCommentTimeDistributionByDay(){
        return commentAnalysisService.getCommentTimeDistributionByDay();
    }
    @GetMapping("/CommentWordCloud")
    public List<Map<String, Object>> getCommentWordCloud(
            @RequestParam(value = "topN", defaultValue = "100") int topN) {
        return commentAnalysisService.getCommentWordCloud(topN);
    }
    @GetMapping("/getsentimentStats")
    public Map<String ,Object> getSentimentStats(){
        return commentAnalysisService.getSentimentStats();
    }

    @GetMapping("/getsentimentTrend")
    public Map<String ,Object> getsentimentTrend(){
        return commentAnalysisService.getCommentSentimentLikeTrend();
    }
    @GetMapping("/getIPData")
    public  Map<String,Object> getIPdata(){
        return commentAnalysisService.getIPdata();
    }

    @GetMapping("/ALLSentiTend")
    public Map<String, Object> getAllSentimentTrend() {
        return commentAnalysisService.getAllSentimentTrend();
    }

    @GetMapping("/getsentimentDistribution")
    public Map<String ,Object> getsentimentDistribution(){
        return commentAnalysisService.getsentimentDistribution();
    }
    @GetMapping("/getwordweights")
    public Map<String,Object> extractKeywordsWithWeights(){
        return commentAnalysisService.extractKeywordsWithWeights();
    }
    @GetMapping("/getKeywordCoOccurrence")
    public Map<String,Object> getKeywordCoOccurrenceData(){
        return commentAnalysisService.getKeywordCoOccurrenceData();
    }
    @GetMapping("/getPositiveWordCloud")
    public List<Map<String, Object>> getpositiveWordCloud(){
        return commentAnalysisService.getPositiveWordCloud();
    }
    @GetMapping("/getNegativeWordCloud")
    public List<Map<String, Object>> getnegativeWordCloud(){
        return commentAnalysisService.getNegativeWordCloud();
    }
    @GetMapping("/getNeutralWordCloud")
    public List<Map<String, Object>> getneutralWordCloud(){
        return commentAnalysisService.getNeutralWordCloud();
    }
    @GetMapping("/getUserSentimentActivity")
    public Map<String,Object>getUserSentimentActivity(){
        return commentAnalysisService.getUserSentimentActivity();
    }
}