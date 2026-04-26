package com.bilibili_review.backbone.service;

import com.bilibili_review.backbone.repository.VideoRepository;
import com.bilibili_review.backbone.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatisticsService {
    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CommentRepository commentRepository;

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 获取视频总数
            long totalVideos = videoRepository.count();
            statistics.put("totalVideos", totalVideos);
            
            // 获取最高点赞视频的UP主
            String mostLikedCreator = videoRepository.findTopByOrderByLikeCountDesc()
                    .map(video -> video.getAuthor())
                    .orElse("暂无数据");
            statistics.put("mostLikedCreator", mostLikedCreator);
            
            // 获取最活跃评论城市（取前三个）
            List<String> activeCities = commentRepository.findMostActiveCities();
            String mostActiveCity = activeCities.isEmpty() ? "暂无数据" : 
                activeCities.size() == 1 ? activeCities.get(0) :
                activeCities.get(0) + "等" + activeCities.size() + "个城市";
            statistics.put("mostActiveCity", mostActiveCity);
            
            // 添加城市列表（如果需要显示更多城市）
            statistics.put("activeCities", activeCities);
        } catch (Exception e) {
            e.printStackTrace();
            // 设置默认值
            statistics.put("totalVideos", 0);
            statistics.put("mostLikedCreator", "暂无数据");
            statistics.put("mostActiveCity", "暂无数据");
            statistics.put("activeCities", List.of());
        }
        
        return statistics;
    }
} 