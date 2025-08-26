// src/main/java/com/example/eti/repo/KnowledgeArticleRepository.java
package com.example.selfService.repository;

import com.example.selfService.model.KnowledgeArticle;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface KnowledgeArticleRepository extends MongoRepository<KnowledgeArticle, String> {
    List<KnowledgeArticle> findByActiveTrue();
}
