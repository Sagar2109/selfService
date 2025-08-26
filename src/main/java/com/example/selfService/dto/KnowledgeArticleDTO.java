// src/main/java/com/example/eti/dto/KnowledgeArticleDTO.java
package com.example.selfService.dto;

import java.util.List;

public record KnowledgeArticleDTO(
        String id,
        String title,
        String content,
        List<String> tags,
        boolean active
) {}
