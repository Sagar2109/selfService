// src/main/java/com/example/eti/dto/QueryRequest.java
package com.example.selfService.dto;

import jakarta.validation.constraints.NotBlank;

public record QueryRequest(
        @NotBlank String queryText,
        String source
) {}
