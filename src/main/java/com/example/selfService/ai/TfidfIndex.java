// src/main/java/com/example/eti/ai/TfidfIndex.java
package com.example.selfService.ai;


import com.example.selfService.model.KnowledgeArticle;

import java.util.*;

public class TfidfIndex {
    private final Map<String,Integer> vocab = new HashMap<>();
    private final Map<String,double[]> articleVectors = new HashMap<>();
    private double[] idf; // aligned with vocab
    private int dim;

    public void rebuild(List<KnowledgeArticle> articles) {
        vocab.clear();
        articleVectors.clear();
        // 1) Build vocab & DF
        Map<String,Integer> df = new HashMap<>();
        List<List<String>> tokenized = new ArrayList<>();
        for (KnowledgeArticle a : articles) {
            List<String> toks = TextUtils.tokenize(a.getTitle() + " " + a.getContent());
            tokenized.add(toks);
            toks.stream().distinct().forEach(tok -> df.merge(tok,1,Integer::sum));
        }
        int i = 0;
        for (String term : df.keySet()) vocab.put(term, i++);
        dim = vocab.size();
        idf = new double[dim];
        int N = Math.max(1, articles.size());
        for (Map.Entry<String,Integer> e : vocab.entrySet()) {
            int dfi = df.getOrDefault(e.getKey(), 1);
            idf[e.getValue()] = Math.log((N + 1.0) / (dfi + 1.0)) + 1.0; // smoothed IDF
        }
        // 2) Build vectors
        for (int j = 0; j < articles.size(); j++) {
            KnowledgeArticle a = articles.get(j);
            double[] vec = tfidf(tokenized.get(j));
            normalize(vec);
            articleVectors.put(a.getId(), vec);
        }
    }

    private double[] tfidf(List<String> toks) {
        double[] v = new double[dim];
        if (dim == 0 || toks.isEmpty()) return v;
        Map<String,Integer> tf = new HashMap<>();
        toks.forEach(t -> tf.merge(t,1,Integer::sum));
        int maxf = tf.values().stream().max(Integer::compareTo).orElse(1);
        for (Map.Entry<String,Integer> e : tf.entrySet()) {
            Integer idx = vocab.get(e.getKey());
            if (idx == null) continue;
            double tfNorm = 0.5 + 0.5 * (e.getValue() / (double) maxf); // augmented TF
            v[idx] = tfNorm * idf[idx];
        }
        return v;
    }

    public List<Scored> topK(String query, int k) {
        double[] q = tfidf(TextUtils.tokenize(query));
        normalize(q);
        PriorityQueue<Scored> pq = new PriorityQueue<>(Comparator.comparingDouble(s -> -s.score));
        for (Map.Entry<String,double[]> e : articleVectors.entrySet()) {
            double score = cosine(q, e.getValue());
            pq.offer(new Scored(e.getKey(), score));
        }
        List<Scored> out = new ArrayList<>();
        for (int i = 0; i < k && !pq.isEmpty(); i++) out.add(pq.poll());
        return out;
    }

    private static void normalize(double[] v) {
        double norm = 0.0;
        for (double x : v) norm += x*x;
        norm = Math.sqrt(norm);
        if (norm == 0) return;
        for (int i = 0; i < v.length; i++) v[i] /= norm;
    }

    private static double cosine(double[] a, double[] b) {
        int n = Math.min(a.length, b.length);
        double s = 0;
        for (int i = 0; i < n; i++) s += a[i]*b[i];
        return s;
    }

    public record Scored(String articleId, double score) {}
}
