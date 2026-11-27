
import java.io.IOException;
import java.util.*;
import java.nio.file.*;
import java.io.*;

public class InvertedIndexDemo {

    public static void main(String[] args) throws IOException {

        // Step 1: Build the index
        InvertedIndex.buildIndex();

        Scanner sc = new Scanner(System.in);
        Path historyFile = Paths.get("search_history.txt");

        List<String> searchHistory = new ArrayList<>();
        if (Files.exists(historyFile)) {
            searchHistory = Files.readAllLines(historyFile);
        }
        System.out.println("=== Smart File Search Engine ===");

        while (true) {

            System.out.print("\nEnter word to search (or exit): ");
            String word = sc.nextLine().trim();

            if (word.equalsIgnoreCase("exit")) {
                System.out.println("Search Engine Closed!");
                break;
            }
            if (word.equalsIgnoreCase("history")) {

                System.out.println("\n=== Search History ===");

                if (searchHistory.isEmpty()) {
                    System.out.println("No search history yet.");
                } else {
                    for (int i = 0; i < searchHistory.size(); i++) {
                        System.out.println((i + 1) + ". " + searchHistory.get(i));
                    }
                }

                continue;
            }

            if (word.isEmpty()){
                System.out.println("Please enter a word.");
                continue;
            }
            searchHistory.add(word);
            Files.write(
                    historyFile,
                    searchHistory,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            // Step 2: Search for the word
            Map<String, Integer> scores = SearchService.searchWord(word);

            // Step 3: Display the results
            SearchService.displayResults(scores, word);
        }

        sc.close();
    }
}
