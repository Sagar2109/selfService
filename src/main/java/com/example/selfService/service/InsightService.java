// src/main/java/com/example/eti/service/InsightService.java
package com.example.selfService.service;

import com.example.selfService.ai.TfidfIndex;
import com.example.selfService.dto.InsightResponse;
import com.example.selfService.llm.GeminiService;
import com.example.selfService.model.Insight;
import com.example.selfService.model.KnowledgeArticle;
import com.example.selfService.model.QueryEvent;
import com.example.selfService.repository.InsightRepository;
import com.example.selfService.repository.QueryEventRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class InsightService {
    private final QueryEventRepository events;
    private final InsightRepository insights;
    private final KbService kb;
    private final GeminiService geminiService;

    public InsightService(QueryEventRepository events,
                          InsightRepository insights,
                          KbService kb, GeminiService geminiService) {
        this.events = events;
        this.insights = insights;
        this.kb = kb;
        this.geminiService = geminiService;
    }

    /**
     * Handles a user query by:
     *  1. Saving the query event in DB.
     *  2. Searching the knowledge base (TF-IDF index).
     *  3. Picking the top relevant article.
     *  4. Asking Gemini to summarize the answer.
     *  5. Saving the AI insight in DB.
     *  6. Returning a structured response.
     */
    public InsightResponse handleQuery(String queryText, String source) {
        // 1. Save the incoming query event (for tracking / analytics)
        QueryEvent ev = events.save(QueryEvent.builder()
                .userQuery(queryText)
                .timestamp(Instant.now())
                .source(source)
                .build());

        // 2. Search knowledge base using TF-IDF for top 5 relevant matches
        List<TfidfIndex.Scored> hits = kb.search(queryText, 5);
        List<String> topIds = hits.stream()
                .map(TfidfIndex.Scored::articleId)
                .toList();

        // 3. Get the top (most relevant) article (if available)
        KnowledgeArticle topArticle = topIds.stream()
                .map(id -> kb.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);

        // 4. Call Gemini service to generate summary answer
        //    Passing query + title + content of top article (if exists)
        String summary = geminiService.summarize(
                queryText,
                topArticle != null ? topArticle.getTitle() : "No Title",
                topArticle != null ? topArticle.getContent() : "No relevant article found."
        );

        // 5. Save AI-generated insight in DB
        Insight ins = insights.save(Insight.builder()
                .queryEventId(ev.getId())
                .summarizedAnswer(summary)
                .topArticleIds(topIds)
                .createdAt(Instant.now())
                .build());

        // 6. Convert search hits into response-friendly format
        List<InsightResponse.ArticleHit> mappedArticles = hits.stream().map(h -> {
            String title = kb.findById(h.articleId())
                    .map(KnowledgeArticle::getTitle)
                    .orElse("Unknown");
            return new InsightResponse.ArticleHit(h.articleId(), title, round(h.score()));
        }).toList();

        // 7. Return structured response with summary + supporting articles
        return new InsightResponse(ins.getId(), summary, mappedArticles);
    }


    public Optional<Insight> getInsight(String id) {
        return insights.findById(id);
    }

    private static double round(double d) {
        return Math.round(d * 1000.0) / 1000.0;
    }
}
