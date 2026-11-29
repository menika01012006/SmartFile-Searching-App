
package com.menika.smartsearch;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.Map;
@CrossOrigin(origins = "*")
@RestController

public class SearchController {

    @Value("${search.documents-path}")
    private String documentsPath;

    @PostConstruct
    public void initializeIndex() throws IOException {
        InvertedIndex.buildIndex(documentsPath);
        System.out.println("Document index built successfully!");
    }

    @GetMapping("/api/search")
    public Map<String, Integer> search(
            @RequestParam String query) throws IOException {

        return SearchService.searchWord(query);
    }
}
