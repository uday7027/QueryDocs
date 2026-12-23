package com.ducuquery.docuquery.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    private final TokenTextSplitter textSplitter =
            TokenTextSplitter.builder()
                    .withChunkSize(800)
                    .withChunkOverlap(100)
                    .build();

    private final Path uploadDirectory =
            Paths.get("uploads");

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public Map<String, Object> ingestPdf(MultipartFile file)
            throws IOException {

        // 1. Validate PDF
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files allowed");
        }

        // 2. Generate unique document ID
        String documentId = UUID.randomUUID().toString();

        Files.createDirectories(uploadDirectory);

        Path pdfPath = uploadDirectory.resolve(documentId + ".pdf");

        // 3. Save original PDF
        Files.copy(file.getInputStream(), pdfPath);

        // 4. Read PDF
        PagePdfDocumentReader pdfReader =
                new PagePdfDocumentReader(
                        pdfPath.toUri().toString(),
                        PdfDocumentReaderConfig.builder()
                                .withPagesPerDocument(1)
                                .build()
                );

        List<Document> extractedDocuments = pdfReader.read();

        if (extractedDocuments.isEmpty()) {
            throw new IllegalArgumentException(
                    "No readable text found in PDF");
        }

        // 5. Attach document metadata
        List<Document> enrichedDocuments = new ArrayList<>();

        for (Document document : extractedDocuments) {

            Map<String, Object> metadata =
                    new HashMap<>(document.getMetadata());

            metadata.put("documentId", documentId);
            metadata.put("fileName", originalName);

            enrichedDocuments.add(
                    new Document(document.getText(), metadata)
            );
        }

        // 6. Split into chunks
        List<Document> chunks =
                textSplitter.split(enrichedDocuments);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException(
                    "No text chunks generated from PDF");
        }

        // 7. Store chunks in Qdrant
        vectorStore.add(chunks);

        // 8. Return ingestion result
        return Map.of(
                "documentId", documentId,
                "fileName", originalName,
                "pagesExtracted", extractedDocuments.size(),
                "chunksStored", chunks.size(),
                "status", "SUCCESS"
        );
    }
}
