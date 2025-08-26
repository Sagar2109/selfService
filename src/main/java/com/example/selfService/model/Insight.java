// src/main/java/com/example/eti/model/Insight.java
package com.example.selfService.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Document("insights")
public class Insight {
    @Id
    private String id;
    private String queryEventId;
    private String summarizedAnswer;
    private List<String> topArticleIds; // ranked
    private Instant createdAt;
}
