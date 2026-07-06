package com.umasharma.ragqa.service;

import com.umasharma.ragqa.model.DocumentMetadata;
import com.umasharma.ragqa.repository.DocumentMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Turns an uploaded file into searchable knowledge:
 * <p>
 * 1. Parse it (Tika handles PDF, DOCX, TXT, MD, HTML, ...).
 * 2. Split it into overlapping token-sized chunks — small enough to embed
 *    meaningfully, big enough to keep context coherent.
 * 3. Tag every chunk with the document's id/filename so answers can cite
 *    their source and a whole document can be deleted later.
 * 4. Embed + store the chunks in the pgvector-backed VectorStore.
 */
@Service
@RequiredArgsConstructor
public class DocumentIngestionService {

    private final VectorStore vectorStore;
    private final DocumentMetadataRepository metadataRepository;
    private final TokenTextSplitter splitter = new TokenTextSplitter();

    public DocumentMetadata ingest(MultipartFile file) throws IOException {
        UUID documentId = UUID.randomUUID();

        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };

        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> rawDocs = reader.get();
        List<Document> chunks = splitter.apply(rawDocs);

        chunks.forEach(chunk -> {
            chunk.getMetadata().put("documentId", documentId.toString());
            chunk.getMetadata().put("filename", file.getOriginalFilename());
        });

        vectorStore.add(chunks);

        DocumentMetadata metadata = new DocumentMetadata(
                documentId,
                file.getOriginalFilename(),
                chunks.size(),
                Instant.now());
        return metadataRepository.save(metadata);
    }

    public List<DocumentMetadata> listAll() {
        return metadataRepository.findAll();
    }

    public void delete(UUID documentId) {
        // Remove every chunk tagged with this document's id from the vector store...
        vectorStore.delete("documentId == '" + documentId + "'");
        // ...then the metadata row itself.
        metadataRepository.deleteById(documentId);
    }
}
