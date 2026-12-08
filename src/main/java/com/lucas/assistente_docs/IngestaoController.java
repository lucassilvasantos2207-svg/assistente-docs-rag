package com.lucas.assistente_docs;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IngestaoController {

    private final IngestaoService service;

    public IngestaoController(IngestaoService service) {
        this.service = service;
    }

    @PostMapping("/ingestao")
    public Map<String, Object> ingerir() {
        return Map.of("chunksSalvos", service.ingerir());
    }
}