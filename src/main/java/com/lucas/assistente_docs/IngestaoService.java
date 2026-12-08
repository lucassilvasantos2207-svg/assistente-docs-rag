package com.lucas.assistente_docs;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class IngestaoService {

    private final VectorStore vectorStore;

    @Value("classpath:/docs/documento.pdf")
    private Resource documento;

    public IngestaoService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingerir() {
        List<Document> paginas = new TikaDocumentReader(documento).get();
        List<Document> chunks = new TokenTextSplitter().apply(paginas);
        vectorStore.add(chunks);
        return chunks.size();
    }
}