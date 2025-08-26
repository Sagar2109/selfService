// src/main/java/com/example/eti/service/KbService.java
package com.example.selfService.service;

import com.example.selfService.ai.TfidfIndex;
import com.example.selfService.model.KnowledgeArticle;
import com.example.selfService.repository.KnowledgeArticleRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class KbService {
    private final KnowledgeArticleRepository repo;
    private final AtomicReference<TfidfIndex> indexRef = new AtomicReference<>(new TfidfIndex());

    public KbService(KnowledgeArticleRepository repo) {
        this.repo = repo;
        rebuildIndex();
    }

    public List<KnowledgeArticle> listActive() {
        return repo.findByActiveTrue();
    }

    public KnowledgeArticle save(KnowledgeArticle a) {
        KnowledgeArticle saved = repo.save(a);
        rebuildIndex();
        return saved;
    }

    public Optional<KnowledgeArticle> findById(String id) {
        return repo.findById(id);
    }

    public void rebuildIndex() {
        List<KnowledgeArticle> active = repo.findByActiveTrue();
        TfidfIndex idx = new TfidfIndex();
        idx.rebuild(active);
        indexRef.set(idx);
    }

    public List<TfidfIndex.Scored> search(String query, int k) {
        return indexRef.get().topK(query, k);
    }
}
