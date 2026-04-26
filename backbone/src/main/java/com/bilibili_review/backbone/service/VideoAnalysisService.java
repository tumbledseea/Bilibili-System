package com.bilibili_review.backbone.service;

import com.bilibili_review.backbone.entity.Comment;
import com.bilibili_review.backbone.entity.Video;
import com.bilibili_review.backbone.repository.VideoRepository;
import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.ObjectError;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class VideoAnalysisService {
    @Autowired
    private VideoRepository videoRepository;

    /**
     * 获取视频统计分析数据
     */
    public Map<String, Object> getVideoAnalysis() {
        Map<String, Object> analysis = new HashMap<>();

        try {
            // 获取视频总数
            long totalVideos = videoRepository.count();
            analysis.put("totalVideos", totalVideos);

            // 获取最高点赞视频
            String mostLikedVideo = videoRepository.findTopByOrderByLikeCountDesc()
                    .map(Video::getTitle)
                    .orElse("暂无数据");
            analysis.put("mostLikedVideo", mostLikedVideo);

            // 获取最高点赞视频的UP主
            String mostLikedCreator = videoRepository.findTopByOrderByLikeCountDesc()
                    .map(Video::getAuthor)
                    .orElse("暂无数据");
            analysis.put("mostLikedCreator", mostLikedCreator);

        } catch (Exception e) {
            e.printStackTrace();
            // 设置默认值
            analysis.put("totalVideos", 0);
            analysis.put("mostLikedVideo", "暂无数据");
            analysis.put("mostLikedCreator", "暂无数据");
        }

        return analysis;
    }

    /**
     * 分页获取视频数据
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param sortParam 排序参数，格式为"字段名,排序方向"，如"publishTime,desc"
     */
    public Map<String, Object> getVideoPage(int page, int size, String keyword, String sortParam) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 解析排序参数
            String[] sortParams = sortParam.split(",");
            String sortField = sortParams[0];
            Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") ? 
                    Sort.Direction.ASC : Sort.Direction.DESC;
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
            Page<Video> videoPage;
            
            // 如果有关键词，按标题或作者进行搜索
            if (keyword != null && !keyword.trim().isEmpty()) {
                videoPage = videoRepository.findByTitleContainingOrAuthorContaining(keyword, keyword, pageable);
            } else {
                videoPage = videoRepository.findAll(pageable);
            }
            
            // 转换为前端所需格式
            List<Map<String, Object>> videos = videoPage.getContent().stream()
                    .map(video -> {
                        Map<String, Object> videoMap = new HashMap<>();
                        videoMap.put("id", video.getId());
                        videoMap.put("title", video.getTitle());
                        videoMap.put("tags", video.getTags());
                        videoMap.put("category", video.getCategory());
                        videoMap.put("author", video.getAuthor());
                        videoMap.put("publishTime", video.getPublishTime());
                        videoMap.put("url", video.getUrl());
                        videoMap.put("viewCount", video.getViewCount());
                        videoMap.put("danmuCount", video.getDanmuCount());
                        videoMap.put("commentCount", video.getCommentCount());
                        videoMap.put("favoriteCount", video.getFavoriteCount());
                        videoMap.put("likeCount", video.getLikeCount());
                        videoMap.put("score", video.getScore());
                        return videoMap;
                    })
                    .collect(Collectors.toList());
            
            result.put("content", videos);
            result.put("totalElements", videoPage.getTotalElements());
            result.put("totalPages", videoPage.getTotalPages());
            result.put("currentPage", videoPage.getNumber());
            result.put("size", videoPage.getSize());
            result.put("first", videoPage.isFirst());
            result.put("last", videoPage.isLast());
            
        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", "获取视频列表失败");
            result.put("content", new ArrayList<>());
            result.put("totalElements", 0);
            result.put("totalPages", 0);
            result.put("currentPage", page);
            result.put("size", size);
            result.put("first", true);
            result.put("last", true);
        }
        
        return result;
    }
    
    /**
     * 获取视频发布时间趋势数据
     * @param period 时间周期，可选值：daily(按天)、monthly(按月)、yearly(按年)
     * @param limit 限制返回的数据点数量
     * @return 时间趋势数据列表
     */
    public List<Map<String, Object>> getVideoTimeTrend(String period, int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            // 获取所有视频
            List<Video> allVideos = videoRepository.findAll();
            
            // 按发布时间过滤有效的视频数据
            List<Video> validVideos = allVideos.stream()
                    .filter(video -> video.getPublishTime() != null)
                    .collect(Collectors.toList());
            
            // 根据周期选择不同的时间格式
            DateTimeFormatter formatter;
            
            switch (period.toLowerCase()) {
                case "daily":
                    formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    break;
                case "yearly":
                    formatter = DateTimeFormatter.ofPattern("yyyy");
                    break;
                case "monthly":
                default:
                    formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                    break;
            }
            
            // 按时间段分组并计数视频数量 (使用格式化而不是truncatedTo)
            Map<String, Long> timeCounts = validVideos.stream()
                    .collect(Collectors.groupingBy(
                            video -> video.getPublishTime().format(formatter),
                            Collectors.counting()
                    ));
            
            // 获取所有时间段并排序
            List<String> timeKeys = new ArrayList<>(timeCounts.keySet());
            Collections.sort(timeKeys);
            
            // 如果需要限制数据点数量，只取最近的数据点
            if (timeKeys.size() > limit) {
                timeKeys = timeKeys.subList(timeKeys.size() - limit, timeKeys.size());
            }
            
            // 构建结果数据
            for (String timeKey : timeKeys) {
                Map<String, Object> dataPoint = new HashMap<>();
                dataPoint.put("date", timeKey);
                dataPoint.put("count", timeCounts.get(timeKey));
                result.add(dataPoint);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            // 如果出错，返回空列表
            return new ArrayList<>();
        }
        
        return result;
    }
    
    /**
     * 获取视频分区分布数据
     * @return 分区分布数据，包含分区名称和视频数量
     */
    public List<Map<String, Object>> getVideoCategoryDistribution() {
        List<Video> allVideos = videoRepository.findAll();
        
        // 按分类统计视频数量
        Map<String, Long> categoryCounts = allVideos.stream()
                .filter(video -> video.getCategory() != null && !video.getCategory().trim().isEmpty())
                .collect(Collectors.groupingBy(
                        Video::getCategory,
                        Collectors.counting()
                ));
        
        // 转换为前端需要的格式
        return categoryCounts.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> categoryData = new HashMap<>();
                    categoryData.put("name", entry.getKey());
                    categoryData.put("value", entry.getValue());
                    return categoryData;
                })
                .collect(Collectors.toList());
    }
    /*
    获得标签及数量
     */
    private Set<String> stopWords = null;

    private Set<String> getStopWords() {
        if (stopWords != null) return stopWords;
        stopWords = new HashSet<>();
        try {
            ClassPathResource resource = new ClassPathResource("static/stop_words.txt");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String word = line.trim();
                    if (!word.isEmpty()) stopWords.add(word);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stopWords;
    }
    /*获取表格类的标签数据和数量*/

    public Map<String, Object> getTableHottags(int page, int size, String keyword, String sortParam) {
        List<Video> allVideos = videoRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder allText = new StringBuilder();
        Map<String, Set<Long>> tagToVideoIds = new HashMap<>(); // 标签 -> 关联视频ID集合

        // 统计标签出现在哪些视频
        for (Video video : allVideos) {
            String tagsStr = video.getTags();
            if (tagsStr == null) continue;
            JiebaSegmenter segmenter = new JiebaSegmenter();
            List<SegToken> tokens = segmenter.process(tagsStr, JiebaSegmenter.SegMode.SEARCH);
            for (SegToken token : tokens) {
                String word = token.word.trim();
                if (word.length() < 2) continue;
                if (stopwords.contains(word)) continue;
                tagToVideoIds.computeIfAbsent(word, k -> new HashSet<>()).add(video.getId());
            }
            allText.append(tagsStr).append(" ");
        }

        // 统计标签出现频率
        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tokens = segmenter.process(allText.toString(), JiebaSegmenter.SegMode.SEARCH);

        Map<String, Integer> freqMap = new HashMap<>();
        for (SegToken token : tokens) {
            String word = token.word.trim();
            if (word.length() < 2) continue;
            if (stopwords.contains(word)) continue;
            freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
        }

        // 计算热度趋势
        Map<String, Integer> recentCount = new HashMap<>();
        Map<String, Integer> prevCount = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (Video video : allVideos) {
            if (video.getPublishTime() == null) continue;
            String tagsStr = video.getTags();
            if (tagsStr == null) continue;
            List<SegToken> videoTokens = segmenter.process(tagsStr, JiebaSegmenter.SegMode.SEARCH);
            for (SegToken token : videoTokens) {
                String word = token.word.trim();
                if (word.length() < 2) continue;
                if (stopwords.contains(word)) continue;
                long days = java.time.Duration.between(video.getPublishTime(), now).toDays();
                if (days <= 7) {
                    recentCount.put(word, recentCount.getOrDefault(word, 0) + 1);
                } else if (days <= 14) {
                    prevCount.put(word, prevCount.getOrDefault(word, 0) + 1);
                }
            }
        }

        // 组装所有标签数据
        List<Map<String, Object>> allTags = new ArrayList<>();
        for (String tag : freqMap.keySet()) {
            // 搜索过滤
            if (keyword != null && !keyword.isEmpty() && !tag.contains(keyword)) continue;
            Map<String, Object> map = new HashMap<>();
            map.put("name", tag);
            map.put("value", freqMap.get(tag));
            map.put("videoCount", tagToVideoIds.getOrDefault(tag, Collections.emptySet()).size());
            int recent = recentCount.getOrDefault(tag, 0);
            int prev = prevCount.getOrDefault(tag, 0);
            String trend;
            if (recent > prev) trend = "上升";
            else if (recent < prev) trend = "下降";
            else trend = "稳定";
            map.put("trend", trend);
            allTags.add(map);
        }
        // 排序
        if (sortParam != null && !sortParam.isEmpty()) {
            String[] arr = sortParam.split(",");
            String sortField = arr[0];
            boolean asc = arr.length > 1 && arr[1].equalsIgnoreCase("asc");

            Comparator<Map<String, Object>> comparator = (a, b) -> {
                Comparable valA = (Comparable) a.get(sortField);
                Comparable valB = (Comparable) b.get(sortField);

                // 处理null值情况
                if (valA == null && valB == null) return 0;
                if (valA == null) return asc ? -1 : 1;
                if (valB == null) return asc ? 1 : -1;

                return asc ? valA.compareTo(valB) : valB.compareTo(valA);
            };

            allTags.sort(comparator);
        } else {
            // 默认按出现次数降序
            allTags.sort((a, b) -> {
                Integer valA = (Integer) a.get("value");
                Integer valB = (Integer) b.get("value");
                if (valA == null && valB == null) return 0;
                if (valA == null) return 1;
                if (valB == null) return -1;
                return valB - valA;
            });
        }

        // 分页
        int fromIndex = Math.max(0, page * size);
        int toIndex = Math.min(allTags.size(), fromIndex + size);
        List<Map<String, Object>> pageList = fromIndex < toIndex ? allTags.subList(fromIndex, toIndex) : new ArrayList<>();

        // 返回分页结构
        Map<String, Object> result = new HashMap<>();
        result.put("content", pageList);
        result.put("totalElements", allTags.size());
        return result;
    }



    /*获得热门标签*/
    public Map<String, Object> getHotTagStats() {
        List<Video> allVideos = videoRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder allText = new StringBuilder();
        for (Video video : allVideos) {
            allText.append(video.getTags()).append(" ");
        }

        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tokens = segmenter.process(allText.toString(), JiebaSegmenter.SegMode.SEARCH);

        Map<String, Integer> freqMap = new HashMap<>();
        for (SegToken token : tokens) {
            String word = token.word.trim();
            if (word.length() < 2) continue; // 过滤过短的词
            if (stopwords.contains(word)) continue;
            freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
        }

        int totalTags = freqMap.size();
        String mostPopularTag = "";
        int maxCount = 0;
        int sum = 0;
        for (Map.Entry<String, Integer> entry : freqMap.entrySet()) {
            sum += entry.getValue();
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostPopularTag = entry.getKey();
            }
        }
        int averageTagPopularity = totalTags > 0 ? (int) sum / 100 : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("totalTags", totalTags);
        result.put("mostPopularTag", mostPopularTag);
        result.put("averageTagPopularity", averageTagPopularity);
        return result;
    }

    /*标签词云*/

    public List<Map<String, Object>> getHotTagWordCloud() {
        List<Video> allvideos = videoRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder allText = new StringBuilder();
        for (Video video:allvideos) {
            allText.append(video.getTags()).append(" ");
        }

        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tokens = segmenter.process(allText.toString(), JiebaSegmenter.SegMode.SEARCH);

        Map<String, Integer> freqMap = new HashMap<>();
        for (SegToken token : tokens) {
            String word = token.word.trim();
            if (word.length() < 2) continue; // 过滤过短的词
            if (stopwords.contains(word)) continue;
            freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
        }

        // 排序取前N
        List<Map.Entry<String, Integer>> sorted = freqMap.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(200)
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : sorted) {
            Map<String, Object> map = new HashMap<>();
            map.put("word", entry.getKey());
            map.put("count", entry.getValue());
            result.add(map);
        }
        return result;
    }

    /*
     * 获取视频标题，点赞，播放数，和点赞播放比
     */
    public List<Map<String, Object>> getVideoStatistics() {
        List<Video> videos = videoRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        DecimalFormat df = new DecimalFormat("#.##"); // 格式化小数点后两位

        for (Video video : videos) {
            Map<String, Object> videoStats = new HashMap<>();

            // 计算点赞播放比（点赞数/播放数）
            double likePlayRatio = 0.0;
            if (video.getViewCount() > 0) {
                likePlayRatio = (double) video.getLikeCount() / video.getViewCount() * 100;
            }

            // 组装数据
            videoStats.put("title", video.getTitle());
            videoStats.put("category",video.getCategory());
            videoStats.put("likes", video.getLikeCount());
            videoStats.put("playCount", video.getViewCount());
            videoStats.put("danmuCount", video.getDanmuCount());
            videoStats.put("commentCount", video.getCommentCount());
            videoStats.put("favoriteCount", video.getFavoriteCount());
            videoStats.put("likePlayRatio", df.format(likePlayRatio) + "%");

            result.add(videoStats);
        }

        return result;
    }

}
