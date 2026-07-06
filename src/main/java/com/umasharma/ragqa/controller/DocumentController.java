package com.umasharma.ragqa.controller;

import com.umasharma.ragqa.model.DocumentMetadata;
import com.umasharma.ragqa.model.IngestResponse;
import com.umasharma.ragqa.service.DocumentIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentIngestionService ingestionService;

    @PostMapping(consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public IngestResponse upload(@RequestParam("file") MultipartFile file) throws IOException {
        DocumentMetadata saved = ingestionService.ingest(file);
        return new IngestResponse(saved.getId(), saved.getFilename(), saved.getChunkCount());
    }

    @GetMapping
    public List<DocumentMetadata> list() {
        return ingestionService.listAll();
    }

    @DeleteMapping("/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID documentId) {
        ingestionService.delete(documentId);
    }
}
