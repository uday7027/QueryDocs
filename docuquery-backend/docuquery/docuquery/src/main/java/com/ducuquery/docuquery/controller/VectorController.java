
package com.ducuquery.docuquery.controller;

import com.ducuquery.docuquery.service.VectorStoreService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vectors")
public class VectorController {

    private final VectorStoreService vectorStoreService;

    public VectorController(VectorStoreService vectorStoreService) {
        this.vectorStoreService = vectorStoreService;
    }

    @PostMapping("/sample")
    public String addDocuments() {

        vectorStoreService.addSampleDocuments();

        return "Sample documents added successfully!";
    }

    @GetMapping("/search")
    public List<Document> search(@RequestParam String query) {

        return vectorStoreService.search(query);
    }
}
