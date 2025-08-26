// src/main/java/com/example/eti/repo/QueryEventRepository.java
package com.example.selfService.repository;


import com.example.selfService.model.QueryEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QueryEventRepository extends MongoRepository<QueryEvent, String> {}
