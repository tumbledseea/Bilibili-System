package com.bilibili_review.backbone.controller;

import com.bilibili_review.backbone.service.VideoAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.rmi.MarshalledObject;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/video-analysis")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class VideoAnalysisController {
    @Autowired
    private VideoAnalysisService videoAnalysisService;

    @GetMapping("/analysis")
    public Map<String, Object> getVideoAnalysis() {
        return videoAnalysisService.getVideoAnalysis();
    }

    @GetMapping("/videos")
    public Map<String, Object> getVideoList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "publishTime,desc") String sort) {
        return videoAnalysisService.getVideoPage(page, size, keyword, sort);
    }

    /**
     * 获取视频发布时间趋势数据
     * @param period 时间周期，可选值：daily(按天)、monthly(按月)、yearly(按年)，默认为monthly
     * @param limit 限制返回的数据点数量，默认为12
     * @return 时间趋势数据列表
     */
    @GetMapping("/time-trend")
    public List<Map<String, Object>> getVideoTimeTrend(
            @RequestParam(defaultValue = "daily") String period,
            @RequestParam(defaultValue = "31") int limit) {
        return videoAnalysisService.getVideoTimeTrend(period, limit);
    }

    /**
     * 获取视频分区分布数据
     * @return 分区分布数据列表
     */
    @GetMapping("/category-distribution")
    public List<Map<String, Object>> getVideoCategoryDistribution() {
        return videoAnalysisService.getVideoCategoryDistribution();
    }
    /*
    获得视频的标签表格统计
     */
    @GetMapping("/hottags_table")
    public Map<String,Object> getTableHottags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "value,desc") String sort) {
        return videoAnalysisService.getTableHottags(page,size,keyword,sort);
    }

    @GetMapping("/hottags_stat")
    public Map<String, Object> getHotTagStats(){
        return videoAnalysisService.getHotTagStats();
    }

    @GetMapping("/hottag_wordcloud")
    public List<Map<String,Object>> getHotTagWordCloud(){
        return videoAnalysisService.getHotTagWordCloud();
    }
    @GetMapping("/video_stats")
    public List<Map<String,Object>> getVideoStatistics(){
        return videoAnalysisService.getVideoStatistics();
    }

}
