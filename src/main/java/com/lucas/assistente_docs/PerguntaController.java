package com.lucas.assistente_docs;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PerguntaController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public PerguntaController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultSystem("""
                    Você responde perguntas usando somente o contexto fornecido.
                    Se a resposta não estiver no contexto, diga que não encontrou
                    essa informação no documento. Responda em português.
                    """)
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .build();
    }

    @PostMapping("/perguntas")
    public Map<String, Object> perguntar(@RequestBody Map<String, String> body) {
        String pergunta = body.get("pergunta");

        String resposta = chatClient.prompt()
                .user(pergunta)
                .call()
                .content();

        List<Document> trechos = vectorStore.similaritySearch(
                SearchRequest.builder().query(pergunta).topK(4).build());

        List<Map<String, String>> fontes = trechos.stream()
                .map(d -> Map.of("trecho", resumir(d.getText())))
                .toList();

        return Map.of("resposta", resposta, "fontes", fontes);
    }

    private String resumir(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.length() > 200 ? texto.substring(0, 200) + "..." : texto;
    }
}