package com.bilibili_review.backbone.controller;

import com.bilibili_review.backbone.model.LDAResult;
import com.bilibili_review.backbone.service.LDAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment-analysis")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class LDAController {

    @Autowired
    private LDAService ldaService;

    @GetMapping("/predictLDA")
    public ResponseEntity<LDAResult> predictLDA(@RequestParam(defaultValue = "4") int numTopics) {
        try {
            LDAResult result = ldaService.analyzeLDA(numTopics);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
} 