package com.bilibili_review.backbone.service;

import com.bilibili_review.backbone.entity.Comment;
import com.bilibili_review.backbone.entity.Video;
import com.bilibili_review.backbone.repository.CommentRepository;
import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.dictionary.stopword.CoreStopWordDictionary;
import com.hankcs.hanlp.seg.common.Term;
import com.hankcs.hanlp.summary.TextRankKeyword;
import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;
import com.hankcs.hanlp.mining.word.TfIdfCounter;
import com.hankcs.hanlp.dictionary.stopword.CoreStopWordDictionary;

import java.util.*;
import java.util.stream.Collectors;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import  java.nio.charset.StandardCharsets;
import  org.springframework.core.io.ClassPathResource;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CommentAnalysisService {
    @Autowired
    private CommentRepository commentRepository;
    public Map<String, Object> getCommentAnalysis() {
        Map<String, Object> analysis = new HashMap<>();

        try {
            // 获取所有评论
            List<Comment> allComments = commentRepository.findAll();

            // 1. 评论总数
            analysis.put("totalComments", allComments.size());

            // 2. 评论作者统计
            Map<String, Long> authorStats = allComments.stream()
                    .collect(Collectors.groupingBy(
                            Comment::getCommentAuthor,
                            Collectors.counting()
                    ));
            analysis.put("authorStats", authorStats);

            // 3. 评论时间分布
            Map<String, Long> timeDistribution = allComments.stream()
                    .collect(Collectors.groupingBy(
                            comment -> comment.getCommentTime().getHour() + "时",
                            Collectors.counting()
                    ));
            analysis.put("timeDistribution", timeDistribution);

            // 4. 评论内容长度统计
            Map<String, Object> contentStats = new HashMap<>();
            contentStats.put("averageLength", allComments.stream()
                    .mapToInt(comment -> comment.getCommentContent().length())
                    .average()
                    .orElse(0));
            contentStats.put("maxLength", allComments.stream()
                    .mapToInt(comment -> comment.getCommentContent().length())
                    .max()
                    .orElse(0));
            contentStats.put("minLength", allComments.stream()
                    .mapToInt(comment -> comment.getCommentContent().length())
                    .min()
                    .orElse(0));
            analysis.put("contentStats", contentStats);

            // 5. 点赞数统计
            Map<String, Object> likeStats = new HashMap<>();
            likeStats.put("averageLikes", allComments.stream()
                    .mapToInt(Comment::getLikeCount)
                    .average()
                    .orElse(0));
            likeStats.put("maxLikes", allComments.stream()
                    .mapToInt(Comment::getLikeCount)
                    .max()
                    .orElse(0));
            analysis.put("likeStats", likeStats);

            // 6. 最新评论列表
            List<Map<String, Object>> recentComments = allComments.stream()
                    .sorted(Comparator.comparing(Comment::getCommentTime).reversed())
                    .limit(10)
                    .map(comment -> {
                        Map<String, Object> commentMap = new HashMap<>();
                        commentMap.put("commentAuthor", comment.getCommentAuthor());
                        commentMap.put("commentTime", comment.getCommentTime());
                        commentMap.put("ipLocation", comment.getIpLocation());
                        commentMap.put("likeCount", comment.getLikeCount());
                        commentMap.put("commentContent", comment.getCommentContent());
                        return commentMap;
                    })
                    .collect(Collectors.toList());
            analysis.put("recentComments", recentComments);

        } catch (Exception e) {
            e.printStackTrace();
            // 设置默认值
            analysis.put("totalComments", 0);
            analysis.put("authorStats", new HashMap<>());
            analysis.put("timeDistribution", new HashMap<>());
            analysis.put("contentStats", new HashMap<>());
            analysis.put("likeStats", new HashMap<>());
            analysis.put("recentComments", new ArrayList<>());
        }

        return analysis;
    }

    public Map<String, Object> getCommentPage(int page, int size, String keyword, String sortStr) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 支持自定义排序
            Sort sort;
            if (sortStr != null && !sortStr.isEmpty()) {
                String[] sortParams = sortStr.split(",");
                String sortField = sortParams[0]; // 排序字段
                Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") ?
                        Sort.Direction.ASC : Sort.Direction.DESC;

                // 根据字段名称确定实际的数据库字段
                if (sortField.equalsIgnoreCase("likes")) {
                    sortField = "likeCount";
                } else if (sortField.equalsIgnoreCase("author")) {
                    sortField = "commentAuthor";
                } else if (sortField.equalsIgnoreCase("time")) {
                    sortField = "commentTime";
                } else if (sortField.equalsIgnoreCase("sentimentcategory")) {
                    sortField = "sentimentcategory";
                }

                sort = Sort.by(direction, sortField);
            } else {
                sort = Sort.by(Sort.Direction.DESC, "commentTime");
            }

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Comment> commentPage;

            // 如果有关键词，按评论内容或作者筛选
            if (keyword != null && !keyword.trim().isEmpty()) {
                commentPage = commentRepository.findByCommentContentContainingOrCommentAuthorContaining(keyword, keyword, pageable);
            } else {
                commentPage = commentRepository.findAll(pageable);
            }

            // 转换为前端所需格式
            List<Map<String, Object>> comments = commentPage.getContent().stream()
                    .map(comment -> {
                        Map<String, Object> commentMap = new HashMap<>();
                        commentMap.put("id", comment.getId());
                        commentMap.put("author", comment.getCommentAuthor());
                        commentMap.put("time", comment.getCommentTime());
                        commentMap.put("location", comment.getIpLocation());
                        commentMap.put("likes", comment.getLikeCount());
                        commentMap.put("content", comment.getCommentContent());
                        commentMap.put("sentimentcategory",comment.getSentimentCategory());
                        return commentMap;
                    })
                    .collect(Collectors.toList());

            result.put("content", comments);
            result.put("totalElements", commentPage.getTotalElements());
            result.put("totalPages", commentPage.getTotalPages());
            result.put("currentPage", commentPage.getNumber());
            result.put("size", commentPage.getSize());
            result.put("first", commentPage.isFirst());
            result.put("last", commentPage.isLast());

        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", "获取评论列表失败");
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
    //获取评论时间分布
    public List<Map<String, Object>> getCommentTimeDistributionByDay() {
        List<Comment> allComments = commentRepository.findAll();
        // 按天分组
        Map<String, Long> dayCounts = allComments.stream()
                .filter(comment -> comment.getCommentTime() != null)
                .collect(Collectors.groupingBy(
                        comment -> comment.getCommentTime().toLocalDate().toString(),
                        Collectors.counting()
                ));
        // 排序
        List<String> sortedDays = new ArrayList<>(dayCounts.keySet());
        Collections.sort(sortedDays);

        // 转换为前端需要的格式
        List<Map<String, Object>> result = new ArrayList<>();
        for (String day : sortedDays) {
            Map<String, Object> map = new HashMap<>();
            map.put("date", day);
            map.put("count", dayCounts.get(day));
            result.add(map);
        }
        return result;
    }
    /*
    评论词云图
    * */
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
    public List<Map<String, Object>> getCommentWordCloud(int topN) {
        List<Comment> allComments = commentRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder allText = new StringBuilder();
        for (Comment comment : allComments) {
            allText.append(comment.getCommentContent()).append(" ");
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
                .limit(topN)
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : sorted) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", entry.getKey());
            map.put("value", entry.getValue());
            result.add(map);
        }
        return result;
    }
    /*
    获取评论情感
     */
    public Map<String, Object> getSentimentStats() {
        Map<String, Object> result = new HashMap<>();

        // 总评论数
        long totalComments = commentRepository.count();

        //  各情感类型总数
        long positiveCount = commentRepository.countBysentimentCategory("正面");
        long negativeCount = commentRepository.countBysentimentCategory("负面");
        long neutralCount = commentRepository.countBysentimentCategory("中性");

        //  百分比
        // 创建DecimalFormat对象，设置格式为保留1位小数
        DecimalFormat df = new DecimalFormat("#.0");

        double positivePercentage = totalComments == 0 ? 0 : (positiveCount * 100.0 / totalComments);
        double negativePercentage = totalComments == 0 ? 0 : (negativeCount * 100.0 / totalComments);
        double neutralPercentage = totalComments == 0 ? 0 : (neutralCount * 100.0 / totalComments);

        // 格式化结果
        String formattedPositive = df.format(positivePercentage);
        String formattedNegative = df.format(negativePercentage);
        String formattedNeutral = df.format(neutralPercentage);

        positivePercentage = Double.parseDouble(formattedPositive);
        negativePercentage = Double.parseDouble(formattedNegative);
        neutralPercentage = Double.parseDouble(formattedNeutral);

        result.put("totalComments", totalComments);
        result.put("positivePercentage", positivePercentage);
        result.put("negativePercentage", negativePercentage);
        result.put("neutralPercentage", neutralPercentage);

        return result;
    }
    /*获取评论与文本情感趋势
    * */
    public Map<String, Object> getCommentSentimentLikeTrend() {
        // 获取所有评论并按点赞数降序排序
        List<Comment> allComments = commentRepository.findAll();

        // 按点赞数排序并取前50
        List<Comment> topComments = allComments.stream()
                .sorted((c1, c2) -> Integer.compare(c2.getLikeCount(), c1.getLikeCount()))
                .limit(50)
                .collect(Collectors.toList());

        // 准备数据
        List<String> categories = new ArrayList<>();
        List<Double> sentimentScores = new ArrayList<>();
        List<Double> likeScores = new ArrayList<>();

        DecimalFormat df = new DecimalFormat("#.000");
        for (Comment c : topComments) {
            categories.add(c.getCommentAuthor());
            String formatedsenti = df.format(c.getSentimentScore());
            Double formasenti =Double.parseDouble(formatedsenti)*100;
            sentimentScores.add(formasenti);
            likeScores.add((c.getLikeCount() - 10) / 40.0);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("categories", categories);
        result.put("sentimentScores", sentimentScores);
        result.put("likeScores", likeScores);
        result.put("totalComments", allComments.size());
        result.put("topCommentsCount", topComments.size());

        return result;
    }
    /*获取ip数据
    * */
    public Map<String, Object> getIPdata() {
        List<Comment> allcomments = commentRepository.findAll();

        // 按IP分组，然后统计每个情感类别的数量
        Map<String, Map<String, Long>> IPSentimentCounts = allcomments.stream()
                .filter(comment -> comment.getIpLocation() != null && !comment.getIpLocation().trim().isEmpty())
                .collect(Collectors.groupingBy(
                        Comment::getIpLocation,
                        Collectors.groupingBy(
                                Comment::getSentimentCategory,
                                Collectors.counting()
                        )
                ));

        // 转换为前端需要的格式，并按照总评论数降序排序
        List<Map<String, Object>> sortedData = IPSentimentCounts.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> IPData = new HashMap<>();
                    String region = entry.getKey();
                    Map<String, Long> sentimentCounts = entry.getValue();

                    // 获取各种情感的评论数，如果没有则默认为0
                    long positiveCount = sentimentCounts.getOrDefault("正面", 0L);
                    long neutralCount = sentimentCounts.getOrDefault("中性", 0L);
                    long negativeCount = sentimentCounts.getOrDefault("负面", 0L);
                    long totalCount = positiveCount + neutralCount + negativeCount;

                    IPData.put("region", region);
                    IPData.put("count", totalCount);
                    IPData.put("positiveCount", positiveCount);
                    IPData.put("neutralCount", neutralCount);
                    IPData.put("negativeCount", negativeCount);

                    return IPData;
                })
                .sorted((a, b) -> {
                    Long countA = (Long) a.get("count");
                    Long countB = (Long) b.get("count");
                    return countB.compareTo(countA);  // 降序排序
                })
                .collect(Collectors.toList());

        // 创建最终的返回Map
        Map<String, Object> result = new HashMap<>();

        // 提取所有数据列表
        List<String> regions = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        List<Long> positiveCounts = new ArrayList<>();
        List<Long> neutralCounts = new ArrayList<>();
        List<Long> negativeCounts = new ArrayList<>();

        // 填充数据
        for (Map<String, Object> data : sortedData) {
            regions.add((String) data.get("region"));
            counts.add((Long) data.get("count"));
            positiveCounts.add((Long) data.get("positiveCount"));
            neutralCounts.add((Long) data.get("neutralCount"));
            negativeCounts.add((Long) data.get("negativeCount"));
        }

        // 将数据放入结果Map
        result.put("region", regions);
        result.put("count", counts);
        result.put("positiveCount", positiveCounts);
        result.put("neutralCount", neutralCounts);
        result.put("negativeCount", negativeCounts);

        return result;
    }
    /*获取所有的情感类别趋势数据
    * */

    public Map<String, Object> getAllSentimentTrend() {
        List<Comment> allComments = commentRepository.findAll();

        // 按日期分组并计算每天的情感分布
        Map<LocalDate, List<Comment>> commentsByDate = allComments.stream()
                .filter(comment -> comment.getCommentTime() != null)
                .collect(Collectors.groupingBy(
                        comment -> comment.getCommentTime().toLocalDate()
                ));

        // 获取所有日期并排序
        List<LocalDate> sortedDates = new ArrayList<>(commentsByDate.keySet());
        Collections.sort(sortedDates);

        // 准备返回数据
        List<String> dates = new ArrayList<>();
        List<Double> positivePercentages = new ArrayList<>();
        List<Double> neutralPercentages = new ArrayList<>();
        List<Double> negativePercentages = new ArrayList<>();
        List<Integer> totalComments = new ArrayList<>();

        DecimalFormat df = new DecimalFormat("#.##");

        for (LocalDate date : sortedDates) {
            List<Comment> dayComments = commentsByDate.get(date);
            int total = dayComments.size();

            // 计算各类情感的数量
            long positiveCount = dayComments.stream()
                    .filter(c -> "正面".equalsIgnoreCase(c.getSentimentCategory()))
                    .count();
            long neutralCount = dayComments.stream()
                    .filter(c -> "中性".equalsIgnoreCase(c.getSentimentCategory()))
                    .count();
            long negativeCount = dayComments.stream()
                    .filter(c -> "中性".equalsIgnoreCase(c.getSentimentCategory()))
                    .count();

            // 计算百分比
            double positivePercentage = (double) positiveCount / total * 100;
            double neutralPercentage = (double) neutralCount / total * 100;
            double negativePercentage = (double) negativeCount / total * 100;

            // 添加到结果列表
            dates.add(date.toString());
            positivePercentages.add(Double.parseDouble(df.format(positivePercentage)));
            neutralPercentages.add(Double.parseDouble(df.format(neutralPercentage)));
            negativePercentages.add(Double.parseDouble(df.format(negativePercentage)));
            totalComments.add(total);
        }

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("positivePercentages", positivePercentages);
        result.put("neutralPercentages", neutralPercentages);
        result.put("negativePercentages", negativePercentages);
        result.put("totalComments", totalComments);

        return result;
    }
    /*获取各分区的情感分布
    * */
    public Map<String, Object> getsentimentDistribution() {
        List<Comment> allComments = commentRepository.findAll();

        // 按视频分区分组
        Map<String, List<Comment>> commentsByVideoCategory = allComments.stream()
                .filter(comment -> comment.getVideoCategory() != null)
                .collect(Collectors.groupingBy(Comment::getVideoCategory));

        // 准备返回数据
        List<String> videoCategories = new ArrayList<>(commentsByVideoCategory.keySet());
        List<Double> positiveCounts = new ArrayList<>();
        List<Double> neutralCounts = new ArrayList<>();
        List<Double> negativeCounts = new ArrayList<>();

        // 遍历每个视频分区计算情感分布
        DecimalFormat df = new DecimalFormat("#.##");
        for (String category : videoCategories) {
            List<Comment> categoryComments = commentsByVideoCategory.get(category);
            int total=categoryComments.size();
            // 计算各类情感的数量
            long positiveCount = categoryComments.stream()
                    .filter(c -> "正面".equalsIgnoreCase(c.getSentimentCategory()))
                    .count();
            long neutralCount = categoryComments.stream()
                    .filter(c -> "中性".equalsIgnoreCase(c.getSentimentCategory()))
                    .count();
            long negativeCount = categoryComments.stream()
                    .filter(c -> "负面".equalsIgnoreCase(c.getSentimentCategory()))
                    .count();

            // 添加到结果列表（这里直接使用具体数量而不是百分比）
//            positiveCounts.add((int) positiveCount);
//            neutralCounts.add((int) neutralCount);
//            negativeCounts.add((int) negativeCount);
            // 计算百分比
            double positivePercentage = (double) positiveCount / total * 100;
            double neutralPercentage = (double) neutralCount / total * 100;
            double negativePercentage = (double) negativeCount / total * 100;

            positiveCounts.add(Double.parseDouble(df.format(positivePercentage)));
            neutralCounts.add(Double.parseDouble(df.format(neutralPercentage)));
            negativeCounts.add(Double.parseDouble(df.format(negativePercentage)));
        }

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("partitions", videoCategories);          // 视频分区列表
        result.put("positiveCounts", positiveCounts);       // 每个分区的正面评论数量
        result.put("neutralCounts", neutralCounts);         // 每个分区的中性评论数量
        result.put("negativeCounts", negativeCounts);       // 每个分区的负面评论数量

        return result;
    }
    /*获得关键词抽取
    * */
    public Map<String, Object> extractKeywordsWithWeights() {
        // 1. 获取所有评论
        List<Comment> allComments = commentRepository.findAll();
        Set<String> stopWords = getStopWords();
        // 2. 分词并统计词频
        Map<String, Integer> wordFreq = new HashMap<>();
        Set<String> allowedPOS = new HashSet<>(Arrays.asList("n", "vn", "v", "nr", "ns", "nt", "nz")); // 允许的词性
        int totalComments = 0;

        StringBuilder allText = new StringBuilder();
        for (Comment comment : allComments) {
            if (comment.getCommentContent() != null) {
                allText.append(comment.getCommentContent()).append(" ");
                totalComments++;
            }
        }

        // 分词处理
        List<Term> terms = HanLP.segment(allText.toString());

        // 过滤并统计词频
        for (Term term : terms) {
            String word = term.word;
            String pos = term.nature.toString(); // 获取词性

            // 同时使用停用词和词性进行过滤
            if (!stopWords.contains(word) && allowedPOS.contains(pos)) {
                wordFreq.merge(word, 1, Integer::sum);
            }
        }

        // 3. 计算 TF-IDF
        Map<String, Double> tfidf = new HashMap<>();
        int totalWords = wordFreq.values().stream().mapToInt(Integer::intValue).sum();

        for (Map.Entry<String, Integer> entry : wordFreq.entrySet()) {
            String word = entry.getKey();
            int freq = entry.getValue();

            // 计算 TF
            double tf = (double) freq / totalWords;

            // 计算 IDF (这里简化处理，使用出现次数的倒数)
            double idf = Math.log((double) totalComments / freq);

            // 计算 TF-IDF
            double tfidfValue = tf * idf;
            tfidf.put(word, tfidfValue);
        }

        // 4. 排序并获取前50个关键词
        Map<String, Object> result = new HashMap<>();
        List<String> words = new ArrayList<>();
        List<Double> weights = new ArrayList<>();

        tfidf.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(50)
                .forEach(entry -> {
                    String word = entry.getKey();
                    double weight = entry.getValue();
                    // 格式化权重值为4位小数
                    double roundedWeight = Math.round(weight * 10000.0) *10/ 10000.0;
                    words.add(word);
                    weights.add(roundedWeight);
                });

        // 将词和权重列表添加到结果map中
        result.put("words", words);
        result.put("weights", weights);

        return result;
    }
    /*获得关键词共现网络数据
    * */
    public Map<String, Object> getKeywordCoOccurrenceData() {
        List<Comment> allComments = commentRepository.findAll();

        // 1. 获取所有关键词
        Map<String, Integer> wordFreq = new HashMap<>();
        // 2. 记录词语共现关系
        Map<String, Map<String, Integer>> coOccurrence = new HashMap<>();

        for (Comment comment : allComments) {
            if (comment.getCommentContent() == null) continue;

            // 使用已有的分词方法获取评论中的关键词
            List<Term> terms = HanLP.segment(comment.getCommentContent());
            List<String> keywords = terms.stream()
                    .filter(term -> {
                        String pos = term.nature.toString();
                        // 只保留名词、动词等实意词
                        return pos.startsWith("n") || pos.startsWith("v") || pos.startsWith("a");
                    })
                    .map(term -> term.word)
                    .collect(Collectors.toList());

            // 统计词频
            for (String word : keywords) {
                wordFreq.merge(word, 1, Integer::sum);
            }

            // 统计共现关系
            for (int i = 0; i < keywords.size(); i++) {
                for (int j = i + 1; j < keywords.size(); j++) {
                    String word1 = keywords.get(i);
                    String word2 = keywords.get(j);

                    // 将共现词对加入统计
                    coOccurrence.computeIfAbsent(word1, k -> new HashMap<>())
                            .merge(word2, 1, Integer::sum);
                    coOccurrence.computeIfAbsent(word2, k -> new HashMap<>())
                            .merge(word1, 1, Integer::sum);
                }
            }
        }

        // 3. 构建返回数据
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();

        // 取词频最高的前50个词作为节点
        List<Map.Entry<String, Integer>> topWords = wordFreq.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(50)
                .collect(Collectors.toList());

        Set<String> selectedWords = new HashSet<>();
        for (Map.Entry<String, Integer> entry : topWords) {
            selectedWords.add(entry.getKey());
            nodes.add(Map.of(
                    "name", entry.getKey(),
                    "value", entry.getValue(),
                    "symbolSize", Math.log(entry.getValue()) * 5 + 20 // 根据词频调整节点大小
            ));
        }

        // 添加共现关系作为连接
        for (String word1 : selectedWords) {
            Map<String, Integer> connections = coOccurrence.get(word1);
            if (connections != null) {
                for (Map.Entry<String, Integer> conn : connections.entrySet()) {
                    String word2 = conn.getKey();
                    if (selectedWords.contains(word2)) {
                        links.add(Map.of(
                                "source", word1,
                                "target", word2,
                                "value", conn.getValue()
                        ));
                    }
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("nodes", nodes);
        result.put("links", links);
        return result;
    }
    /*获取三种情感的词云图数据
    * */
    public List<Map<String, Object>> getPositiveWordCloud() {
        List<Comment> allComments = commentRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder PositiveText = new StringBuilder();
        for (Comment comment : allComments) {
            if(comment.getSentimentCategory().equals("正面")) {
                PositiveText.append(comment.getCommentContent()).append(" ");
            }
        }

        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tokens = segmenter.process(PositiveText.toString(), JiebaSegmenter.SegMode.SEARCH);

        Map<String, Integer> freqMap = new HashMap<>();
        for (SegToken token : tokens) {
            String word = token.word.trim();
            // 过滤条件：长度小于2、包含停用词、包含数字
            if (word.length() < 2) continue; // 过滤过短的词
            if (stopwords.contains(word)) continue; // 过滤停用词
            if (word.matches(".*\\d+.*")) continue; // 过滤包含数字的词
            freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
        }

        // 排序取前N
        List<Map.Entry<String, Integer>> sorted = freqMap.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(50)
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
    public List<Map<String, Object>> getNegativeWordCloud() {
        List<Comment> allComments = commentRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder PositiveText = new StringBuilder();
        for (Comment comment : allComments) {
            if(comment.getSentimentCategory().equals("负面")) {
                PositiveText.append(comment.getCommentContent()).append(" ");
            }
        }

        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tokens = segmenter.process(PositiveText.toString(), JiebaSegmenter.SegMode.SEARCH);

        Map<String, Integer> freqMap = new HashMap<>();
        for (SegToken token : tokens) {
            String word = token.word.trim();
            // 过滤条件：长度小于2、包含停用词、包含数字
            if (word.length() < 2) continue; // 过滤过短的词
            if (stopwords.contains(word)) continue; // 过滤停用词
            if (word.matches(".*\\d+.*")) continue; // 过滤包含数字的词
            freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
        }

        // 排序取前N
        List<Map.Entry<String, Integer>> sorted = freqMap.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(50)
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
    public List<Map<String, Object>> getNeutralWordCloud() {
        List<Comment> allComments = commentRepository.findAll();
        Set<String> stopwords = getStopWords();
        StringBuilder PositiveText = new StringBuilder();
        for (Comment comment : allComments) {
            if(comment.getSentimentCategory().equals("中性")) {
                PositiveText.append(comment.getCommentContent()).append(" ");
            }
        }

        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tokens = segmenter.process(PositiveText.toString(), JiebaSegmenter.SegMode.SEARCH);

        Map<String, Integer> freqMap = new HashMap<>();
        for (SegToken token : tokens) {
            String word = token.word.trim();
            // 过滤条件：长度小于2、包含停用词、包含数字
            if (word.length() < 2) continue; // 过滤过短的词
            if (stopwords.contains(word)) continue; // 过滤停用词
            if (word.matches(".*\\d+.*")) continue; // 过滤包含数字的词
            freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
        }

        // 排序取前N
        List<Map.Entry<String, Integer>> sorted = freqMap.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(50)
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

    /**
     * 获取用户活跃度和情感关联数据
     * @return 用户活跃度和情感分析数据
     */
    public Map<String, Object> getUserSentimentActivity() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> userSentimentActivity = new ArrayList<>();
        
        try {
            // 获取所有评论
            List<Comment> allComments = commentRepository.findAll().stream()
                    .limit(50)
                    .collect(Collectors.toList());
            
            // 按用户分组统计评论
            Map<String, List<Comment>> userComments = allComments.stream()
                    .collect(Collectors.groupingBy(Comment::getCommentAuthor));
            
            // 计算总体统计信息
            int totalUsers = userComments.size();
            int totalComments = allComments.size();
            double avgCommentsPerUser = totalComments * 1.0 / totalUsers;
            
            // 计算每个用户的活跃度和情感倾向
            for (Map.Entry<String, List<Comment>> entry : userComments.entrySet()) {
                String username = entry.getKey();
                List<Comment> comments = entry.getValue();
                
                // 统计该用户的评论情感分布
                long positiveCount = comments.stream()
                        .filter(c -> "正面".equals(c.getSentimentCategory()))
                        .count();
                long negativeCount = comments.stream()
                        .filter(c -> "负面".equals(c.getSentimentCategory()))
                        .count();
                long neutralCount = comments.stream()
                        .filter(c -> "中性".equals(c.getSentimentCategory()))
                        .count();
                
                // 计算活跃度得分 (0-1之间，相对于平均评论数的比值，最高为1)
                double activityScore = Math.min(1.0, comments.size() / (2.0 * avgCommentsPerUser));
                
                // 计算情感倾向 (-1到1之间)
                double sentimentTendency = (positiveCount - negativeCount) * 1.0 / comments.size();
                
                // 构建用户数据
                Map<String, Object> userData = new HashMap<>();
                userData.put("username", username);
                userData.put("comment_count", comments.size());
                userData.put("positive_count", positiveCount);
                userData.put("negative_count", negativeCount);
                userData.put("neutral_count", neutralCount);
                userData.put("activity_score", activityScore);
                userData.put("sentiment_tendency", sentimentTendency);
                
                userSentimentActivity.add(userData);
            }
            
            // 计算整体情感分布
            Map<String, Double> sentimentDistribution = new HashMap<>();
            long totalPositive = allComments.stream()
                    .filter(c -> "正面".equals(c.getSentimentCategory()))
                    .count();
            long totalNegative = allComments.stream()
                    .filter(c -> "负面".equals(c.getSentimentCategory()))
                    .count();
            long totalNeutral = allComments.stream()
                    .filter(c -> "中性".equals(c.getSentimentCategory()))
                    .count();
            
            sentimentDistribution.put("positive_ratio", totalPositive * 1.0 / totalComments);
            sentimentDistribution.put("negative_ratio", totalNegative * 1.0 / totalComments);
            sentimentDistribution.put("neutral_ratio", totalNeutral * 1.0 / totalComments);
            
            // 构建统计信息
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("total_users", totalUsers);
            statistics.put("total_comments", totalComments);
            statistics.put("avg_comments_per_user", avgCommentsPerUser);
            statistics.put("sentiment_distribution", sentimentDistribution);
            
            // 设置返回结果
            result.put("user_sentiment_activity", userSentimentActivity);
            result.put("statistics", statistics);
            
        } catch (Exception e) {
            e.printStackTrace();
            // 发生错误时返回空数据
            result.put("user_sentiment_activity", new ArrayList<>());
            result.put("statistics", new HashMap<>());
            result.put("error", "获取用户活跃度和情感关联数据失败");
        }
        
        return result;
    }
}
