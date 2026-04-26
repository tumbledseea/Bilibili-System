package com.bilibili_review.backbone.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class LDAResult {
    private List<TopicDistribution> topicDistribution;
    private List<List<TopicWord>> topicWords;
    private List<DocumentTopic> documentTopics;

    @Data
    public static class TopicDistribution {
        private String topicName;
        private Double proportion;
    }

    @Data
    public static class TopicWord {
        private String term;
        private Double weight;
    }

    @Data
    public static class DocumentTopic {
        private String documentId;
        private String content;
        private Map<String, Double> topicProportions;
        private String dominantTopic;
    }
} 