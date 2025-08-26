// src/main/java/com/example/eti/model/QueryEvent.java
package com.example.selfService.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Document("query_events")
public class QueryEvent {
    @Id
    private String id;
    private String userQuery;
    private Instant timestamp;
    private String source; // e.g., "web", "mobile" (optional)
}
