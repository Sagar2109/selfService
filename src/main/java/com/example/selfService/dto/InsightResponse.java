// src/main/java/com/example/eti/dto/InsightResponse.java
package com.example.selfService.dto;

import java.util.List;

public record InsightResponse(
        String insightId,
        String summary,
        List<ArticleHit> hits
) {
    public record ArticleHit(String id, String title, double score) {}
}
