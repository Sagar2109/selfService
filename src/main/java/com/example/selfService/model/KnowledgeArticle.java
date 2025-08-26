// src/main/java/com/example/eti/model/KnowledgeArticle.java
package com.example.selfService.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Document("knowledge_articles")
public class KnowledgeArticle {
    @Id
    private String id;
    private String title;
    private String content;          // full text
    private List<String> tags;       // e.g., ["vpn","windows","network"]
    private boolean active;
}
