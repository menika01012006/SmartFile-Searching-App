package com.menika.smartsearch;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class InvertedIndex {

    static Map<String, Set<String>> index = new HashMap<>();
    static Map<String, Path> filePaths = new HashMap<>();

    // Build the inverted index
    public static void buildIndex(String documentsPath) throws IOException {

    Path folder = Paths.get(documentsPath);

    if (!Files.isDirectory(folder)) {
        throw new IOException(
                "Documents folder not found: " + folder.toAbsolutePath()
        );
    }

    // Clear old data before rebuilding the index
    index.clear();
    filePaths.clear();

    try (DirectoryStream<Path> files =
            Files.newDirectoryStream(folder, "*.txt")) {

        for (Path file : files) {

            String fileName = file.getFileName().toString();

            filePaths.put(fileName, file.toAbsolutePath());

            String content = Files.readString(file);

            String[] words = content.toLowerCase()
                    .split("[^a-z0-9]+");

            for (String word : words) {
                if (!word.isEmpty()) {
                    addToIndex(word, fileName);
                }
            }
        }
    }
}

    // Add a word and its filename to the index
    public static void addToIndex(String word, String fileName) {

        index.putIfAbsent(word, new HashSet<>());
        index.get(word).add(fileName);
    }

    // Display the inverted index
    public static void displayIndex() {

        System.out.println("Inverted Index:");

        for (Map.Entry<String, Set<String>> entry : index.entrySet()) {

            System.out.println(
                    entry.getKey() + " -> " + entry.getValue());
        }
    }
}
