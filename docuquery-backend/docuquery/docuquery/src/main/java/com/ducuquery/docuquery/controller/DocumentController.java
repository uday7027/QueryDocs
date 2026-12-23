
package com.ducuquery.docuquery.controller;

import com.ducuquery.docuquery.service.DocumentIngestionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentIngestionService ingestionService;

    public DocumentController(
            DocumentIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/upload")
    public Map<String, Object> uploadPdf(
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return ingestionService.ingestPdf(file);
    }
}
