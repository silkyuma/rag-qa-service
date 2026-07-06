package com.umasharma.ragqa.model;

import java.util.UUID;

public record IngestResponse(UUID documentId, String filename, int chunkCount) {
}
