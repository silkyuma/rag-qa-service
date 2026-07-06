package com.umasharma.ragqa.model;

import jakarta.validation.constraints.NotBlank;

public record QaRequest(@NotBlank String question) {
}
