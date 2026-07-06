package com.umasharma.ragqa.model;

import java.util.List;

public record QaResponse(String answer, List<String> sources) {
}
