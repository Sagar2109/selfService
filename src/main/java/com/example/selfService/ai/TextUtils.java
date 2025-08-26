// src/main/java/com/example/eti/ai/TextUtils.java
package com.example.selfService.ai;

import java.text.BreakIterator;
import java.util.*;
import java.util.regex.Pattern;

public class TextUtils {
    private static final Pattern NON_WORD = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}]+");
    private static final Set<String> STOP = Set.of(
            "a","an","the","and","or","but","if","then","else","for","to","of",
            "in","on","at","by","with","is","are","was","were","be","been","it",
            "this","that","as","from","up","down","out","over","under","you","your"
    );

    public static List<String> tokenize(String text) {
        String cleaned = NON_WORD.matcher(Optional.ofNullable(text).orElse("").toLowerCase()).replaceAll(" ");
        List<String> out = new ArrayList<>();
        for (String t : cleaned.split("\\s+")) {
            if (t.isBlank()) continue;
            if (STOP.contains(t)) continue;
            out.add(t);
        }
        return out;
    }

    public static List<String> splitSentences(String text, Locale locale) {
        List<String> sentences = new ArrayList<>();
        BreakIterator it = BreakIterator.getSentenceInstance(locale);
        it.setText(Optional.ofNullable(text).orElse(""));
        int start = it.first();
        for (int end = it.next(); end != BreakIterator.DONE; start = end, end = it.next()) {
            String s = text.substring(start, end).trim();
            if (!s.isBlank()) sentences.add(s);
        }
        return sentences;
    }
}
