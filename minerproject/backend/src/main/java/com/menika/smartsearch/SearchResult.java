package com.menika.smartsearch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record SearchResult(
        String fileName,
        int score,
        String content,
        int matchedWordCount) {

    public static List<SearchResult> searchWithContent(String query)
            throws IOException {

        Map<String, Integer> scores = searchWord(query);

        List<SearchResult> results = new ArrayList<>();

        List<String> fileNames = new ArrayList<>(scores.keySet());

        // Sort files by relevance score
        fileNames.sort((a, b) -> Integer.compare(scores.get(b), scores.get(a)));

        for (String fileName : fileNames) {

            Path filePath = InvertedIndex.filePaths.get(fileName);

            if (filePath == null) {
                continue;
            }

            // Read actual document content
            String content = Files.readString(filePath);

            // Count matching word occurrences
            int matchedWordCount = countMatchedWords(content, query);

            SearchResult result = new SearchResult(
                    fileName,
                    scores.get(fileName),
                    content,
                    matchedWordCount);

            results.add(result);
        }

        return results;
    }

}
