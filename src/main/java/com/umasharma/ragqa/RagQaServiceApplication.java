package com.umasharma.ragqa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the RAG Q&A microservice.
 * <p>
 * Upload documents, they get chunked and embedded into a Postgres/pgvector
 * store, and questions are answered by an LLM grounded in that content
 * (Retrieval-Augmented Generation) instead of hallucinating from parametric
 * memory alone.
 */
@SpringBootApplication
public class RagQaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RagQaServiceApplication.class, args);
    }
}
