package com.menika.smartsearch;


import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class SearchService {

    public static Map<String, Integer> searchWord(String query)
            throws IOException {

        query = query.toLowerCase().trim();

        Map<String, Integer> scores = new HashMap<>();

        // Step 1: Split the query into words
        String[] words = query.split("[^a-z0-9]+");

        List<String> queryWords = new ArrayList<>();

        for (String word : words) {
            if (!word.isEmpty() && !queryWords.contains(word)) {
                queryWords.add(word);
            }
        }

        if (queryWords.isEmpty()) {
            return scores;
        }

        Set<String> searchWords = new HashSet<>(queryWords);

        // Step 2: Find files containing ALL query words
        Set<String> matchingFiles = null;

        for (String word : searchWords) {

            Set<String> files = InvertedIndex.index.get(word);

            if (files == null) {
                return scores;
            }

            if (matchingFiles == null) {
                matchingFiles = new HashSet<>(files);
            } else {
                matchingFiles.retainAll(files);
            }

            if (matchingFiles.isEmpty()) {
                return scores;
            }
        }

        // Step 3: Calculate a relevance score for each file
        String normalizedQuery = String.join(" ", queryWords);

        for (String fileName : matchingFiles) {

            Path filePath = InvertedIndex.filePaths.get(fileName);

            if (filePath == null) {
                continue;
            }

            String content = Files.readString(filePath).toLowerCase();

            String normalizedContent = content
                    .replaceAll("[^a-z0-9]+", " ")
                    .trim();

            int score = 0;

            // Give one point for every occurrence of a query word
            for (String token : normalizedContent.split(" ")) {
                if (searchWords.contains(token)) {
                    score++;
                }
            }

            // Bonus if the complete query appears as a phrase
            if (queryWords.size() > 1
                    && normalizedContent.contains(normalizedQuery)) {
                score += 5;
            }

            if (score > 0) {
                scores.put(fileName, score);
            }
        }

        return scores;
    }

    public static void displayResults(Map<String, Integer> scores, String word)
            throws IOException {

        if (scores.isEmpty()) {
            System.out.println("Word not found!");
            return;
        }

        List<String> results = new ArrayList<>(scores.keySet());

        results.sort((a, b) -> Integer.compare(scores.get(b), scores.get(a)));

        System.out.println("\nSearch Results:");

        for (String fileName : results) {

            Path filePath = InvertedIndex.filePaths.get(fileName);
            String content = Files.readString(filePath);

            System.out.println("\nFile: " + fileName);
            System.out.println("Relevance Score: " + scores.get(fileName));
            System.out.println("Content: " + highlightWords(content, word));
            System.out.println("Matched Word Count: "
                    + countMatchedWords(content, word));
            System.out.println("-------------------------");
        }
    }

    public static String highlightWords(String content, String query) {

        String[] words = query.toLowerCase().split("[^a-z0-9]+");

        for (String word : words) {

            if (!word.isEmpty()) {
                content = content.replaceAll(
                        "(?i)(?<![a-z0-9])" + java.util.regex.Pattern.quote(word)
                                + "(?![a-z0-9])",
                        "[$0]");
            }
        }

        return content;
    }

    public static int countMatchedWords(String content, String query) {

        String[] words = query.toLowerCase().split("[^a-z0-9]+");

        String normalizedContent = content.toLowerCase()
                .replaceAll("[^a-z0-9]+", " ")
                .trim();

        int count = 0;

        for (String token : normalizedContent.split(" ")) {

            for (String word : words) {

                if (!word.isEmpty() && token.equals(word)) {
                    count++;
                    break;
                }
            }
        }

        return count;
    }

}

