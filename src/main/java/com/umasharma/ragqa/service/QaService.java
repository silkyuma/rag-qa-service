package com.umasharma.ragqa.service;

import com.umasharma.ragqa.model.QaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * The actual RAG pipeline, written out explicitly (rather than hidden behind
 * a one-line advisor call) so it's obvious what's happening at each step:
 * <p>
 * 1. RETRIEVE — embed the question and pull the top-K most similar chunks
 *    out of pgvector.
 * 2. AUGMENT  — stuff those chunks into the prompt as grounding context,
 *    and instruct the model not to answer beyond them.
 * 3. GENERATE — call the LLM and return its answer plus which source
 *    documents it was allowed to use.
 */
@Service
@RequiredArgsConstructor
public class QaService {

    private static final String SYSTEM_TEMPLATE = """
            You are a helpful assistant answering questions using ONLY the
            context provided below. If the answer is not contained in the
            context, say you don't know instead of guessing.

            CONTEXT:
            {context}
            """;

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public QaResponse answer(String question) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(5)
                .build();

        List<Document> relevant = vectorStore.similaritySearch(searchRequest);

        String context = relevant.isEmpty()
                ? "(no matching documents found)"
                : relevant.stream().map(Document::getText)
                          .reduce("", (a, b) -> a + "\n---\n" + b);

        String answer = chatClient.prompt()
                .system(s -> s.text(SYSTEM_TEMPLATE).param("context", context))
                .user(question)
                .call()
                .content();

        List<String> sources = relevant.stream()
                .map(d -> String.valueOf(d.getMetadata().getOrDefault("filename", "unknown")))
                .distinct()
                .toList();

        return new QaResponse(answer, sources);
    }
}
