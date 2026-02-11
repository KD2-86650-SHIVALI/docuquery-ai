package com.docuquery.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ChunkingService {

    private static final int CHUNK_SIZE = 500;
    private static final int OVERLAP = 50;

    // Chunk plain text
    public List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            chunks.add(text.substring(start, end).trim());
            start += CHUNK_SIZE - OVERLAP;
        }
        return chunks;
    }

    // Chunk CSV — group rows together
    public List<String> chunkCsv(String csvContent) {
        List<String> chunks = new ArrayList<>();
        String[] lines = csvContent.split("\n");

        if (lines.length == 0) return chunks;

        String header = lines[0];
        StringBuilder currentChunk = new StringBuilder(header + "\n");
        int rowCount = 0;

        for (int i = 1; i < lines.length; i++) {
            currentChunk.append(lines[i]).append("\n");
            rowCount++;

            if (rowCount >= 20) {
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder(header + "\n");
                rowCount = 0;
            }
        }

        if (rowCount > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    // Extract simple keywords from text
    public String extractKeywords(String text) {
        String cleaned = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        Set<String> stopWords = Set.of(
            "the", "a", "an", "is", "are", "was", "were",
            "in", "on", "at", "to", "for", "of", "and",
            "or", "but", "not", "with", "this", "that"
        );

        String[] words = cleaned.split(" ");
        StringBuilder keywords = new StringBuilder();

        for (String word : words) {
            if (word.length() > 2 && !stopWords.contains(word)) {
                keywords.append(word).append(" ");
            }
        }

        return keywords.toString().trim();
    }
}