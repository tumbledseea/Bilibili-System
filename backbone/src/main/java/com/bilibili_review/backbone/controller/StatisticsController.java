package com.bilibili_review.backbone.controller;

import com.bilibili_review.backbone.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboardStatistics() {
        return statisticsService.getDashboardStatistics();
    }
} 