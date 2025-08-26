// src/main/java/com/example/eti/repo/InsightRepository.java
package com.example.selfService.repository;

import com.example.selfService.model.Insight;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InsightRepository extends MongoRepository<Insight, String> {}
