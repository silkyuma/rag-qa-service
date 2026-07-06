package com.umasharma.ragqa.controller;

import com.umasharma.ragqa.model.QaRequest;
import com.umasharma.ragqa.model.QaResponse;
import com.umasharma.ragqa.service.QaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/qa")
@RequiredArgsConstructor
public class QaController {

    private final QaService qaService;

    @PostMapping
    public QaResponse ask(@Valid @RequestBody QaRequest request) {
        return qaService.answer(request.question());
    }
}
