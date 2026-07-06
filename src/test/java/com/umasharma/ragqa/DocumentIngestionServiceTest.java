package com.umasharma.ragqa;

import com.umasharma.ragqa.model.DocumentMetadata;
import com.umasharma.ragqa.repository.DocumentMetadataRepository;
import com.umasharma.ragqa.service.DocumentIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DocumentIngestionServiceTest {

    @Test
    void ingestSplitsFileIntoChunksAndStoresMetadata() throws Exception {
        VectorStore vectorStore = mock(VectorStore.class);
        DocumentMetadataRepository repository = mock(DocumentMetadataRepository.class);
        when(repository.save(any(DocumentMetadata.class))).thenAnswer(inv -> inv.getArgument(0));

        DocumentIngestionService service = new DocumentIngestionService(vectorStore, repository);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "handbook.txt",
                "text/plain",
                "Employees get 30 days of paid vacation per year.".getBytes());

        DocumentMetadata result = service.ingest(file);

        assertThat(result.getFilename()).isEqualTo("handbook.txt");
        assertThat(result.getChunkCount()).isGreaterThan(0);
        verify(vectorStore).add(any());
        verify(repository).save(any(DocumentMetadata.class));
    }

    @Test
    void deleteRemovesChunksFromVectorStoreAndMetadataRow() {
        VectorStore vectorStore = mock(VectorStore.class);
        DocumentMetadataRepository repository = mock(DocumentMetadataRepository.class);
        DocumentIngestionService service = new DocumentIngestionService(vectorStore, repository);

        var id = java.util.UUID.randomUUID();
        service.delete(id);

        verify(vectorStore).delete("documentId == '" + id + "'");
        verify(repository).deleteById(id);
    }
}
