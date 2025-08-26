// src/main/java/com/example/eti/controller/ApiController.java
package com.example.selfService.controller;

import com.example.selfService.dto.InsightResponse;
import com.example.selfService.dto.KnowledgeArticleDTO;
import com.example.selfService.dto.QueryRequest;
import com.example.selfService.model.Insight;
import com.example.selfService.model.KnowledgeArticle;
import com.example.selfService.service.InsightService;
import com.example.selfService.service.KbService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping
public class ApiController {
    private final InsightService insightService;
    private final KbService kbService;

    public ApiController(InsightService insights, KbService kb) {
        this.insightService = insights;
        this.kbService = kb;
    }

    @PostMapping("/events/query")
    public ResponseEntity<InsightResponse> query(@Valid @RequestBody QueryRequest req) {
        InsightResponse res = insightService.handleQuery(req.queryText(), req.source());
        return ResponseEntity.created(URI.create("/insights/" + res.insightId())).body(res);
    }

    @GetMapping("/insights/{id}")
    public ResponseEntity<Insight> getInsight(@PathVariable String id) {
        return insightService.getInsight(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- KB Admin (optional) ---
    @GetMapping("/kb")
    public List<KnowledgeArticle> listKb() { return kbService.listActive(); }

    @PostMapping("/kb")
    public ResponseEntity<KnowledgeArticle> createKb(@RequestBody KnowledgeArticleDTO dto) {
        KnowledgeArticle saved = kbService.save(KnowledgeArticle.builder()
                .title(dto.title())
                .content(dto.content())
                .tags(dto.tags())
                .active(dto.active())
                .build());
        return ResponseEntity.created(URI.create("/kb/" + saved.getId())).body(saved);
    }
}
