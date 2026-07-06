package com.umasharma.ragqa;

import com.umasharma.ragqa.model.QaResponse;
import com.umasharma.ragqa.service.QaService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Verifies the RAG pipeline wiring (retrieve -> augment -> generate) without
 * needing a real LLM, embedding model, or database -- VectorStore and
 * ChatClient are mocked so this test runs anywhere, instantly, for free.
 */
class QaServiceTest {

    @Test
    void answerUsesRetrievedChunksAsSourcesAndPassesQuestionToChatClient() {
        VectorStore vectorStore = mock(VectorStore.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);

        Document doc = new Document(
                "Spring Boot is a framework that simplifies building Java applications.",
                Map.of("filename", "spring-boot-overview.txt"));
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(doc));

        when(chatClient.prompt()
                .system(any(Consumer.class))
                .user(anyString())
                .call()
                .content())
                .thenReturn("Spring Boot simplifies building Java applications.");

        QaService qaService = new QaService(vectorStore, chatClient);

        QaResponse response = qaService.answer("What is Spring Boot?");

        assertThat(response.answer()).contains("Spring Boot");
        assertThat(response.sources()).containsExactly("spring-boot-overview.txt");
        verify(vectorStore).similaritySearch(any(SearchRequest.class));
    }
}
