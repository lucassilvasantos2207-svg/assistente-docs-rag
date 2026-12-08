# Assistente de Documentação com RAG

API em **Java / Spring Boot** que responde perguntas **somente com base em um documento** (PDF, Word, texto), usando **RAG** (Retrieval-Augmented Generation) com **Spring AI** e o **Gemini**, do Google.

Se a resposta não está no documento, a API diz que não encontrou a informação, em vez de inventar.

## Como funciona

O projeto tem dois fluxos:

1. **Ingestão** (`POST /ingestao`)
   o documento é lido, dividido em pedaços (chunks), cada pedaço vira um vetor (embedding) e é guardado no vector store.
2. **Pergunta** (`POST /perguntas`)
   a pergunta vira vetor, o sistema busca os pedaços mais parecidos e entrega para a IA responder usando apenas esse contexto. A resposta vem acompanhada dos trechos usados como fonte.

```
PDF -> leitura (Tika) -> chunks -> embeddings (Gemini) -> vector store
                                                              |
pergunta -> embedding -> busca por similaridade --------------+
                              |
                  contexto + pergunta -> Gemini -> resposta + fontes
```

## Tecnologias

- Java 21
- Spring Boot 4.2
- Spring AI 2.1 (`ChatClient`, `QuestionAnswerAdvisor`, `SimpleVectorStore`)
- Apache Tika (leitura de PDF e outros formatos)
- Gemini: `gemini-3.5-flash-lite` (chat) e `gemini-embedding-001` (embeddings)
- Maven

## Como rodar

### Pré-requisitos

- JDK 21 ou superior
- Uma chave de API do Gemini, criada em [aistudio.google.com](https://aistudio.google.com)

### Passo a passo

1. Clone o repositório e entre na pasta.
2. Coloque um PDF em `src/main/resources/docs/` com o nome `documento.pdf`.
3. Defina a chave como variável de ambiente (ela nunca fica no código):

   **Windows (cmd):**
   ```cmd
   set GEMINI_API_KEY=sua-chave
   ```

   **Linux / macOS:**
   ```bash
   export GEMINI_API_KEY=sua-chave
   ```

4. Inicie a aplicação:

   ```cmd
   .\mvnw.cmd spring-boot:run
   ```

   No Linux / macOS: `./mvnw spring-boot:run`

A API sobe em `http://localhost:8080`.

## Usando a API

### 1. Ingerir o documento

Faça isso **uma vez a cada início da aplicação**, porque o vector store fica em memória.

```bash
curl -X POST http://localhost:8080/ingestao
```

Resposta:

```json
{ "chunksSalvos": 2 }
```

### 2. Fazer uma pergunta

```bash
curl -X POST http://localhost:8080/perguntas \
  -H "Content-Type: application/json" \
  -d '{"pergunta": "Sua pergunta sobre o documento"}'
```

A resposta tem dois campos: `resposta` (texto gerado pela IA) e `fontes` (trechos do documento usados como contexto).

Se a pergunta **não** tiver relação com o documento, a IA responde que não encontrou a informação nele.

## Configuração

`src/main/resources/application.properties`:

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.chat.model=gemini-3.5-flash-lite
spring.ai.google.genai.embedding.text.model=gemini-embedding-001
```

Os nomes dos modelos do Gemini mudam com frequência. Se aparecer erro de modelo não disponível, escolha outro na lista de modelos da sua conta.

## Limitações conhecidas

- O vector store é **em memória**: os dados somem quando a aplicação reinicia.
- O documento é **fixo** (`documento.pdf`), sem upload.
- A busca das fontes é feita separadamente da busca que alimenta a resposta, então a lista de `fontes` pode trazer trechos que a resposta não usou.
- Não há autenticação nem limite de uso nos endpoints.

## Próximos passos

- [ ] Upload de arquivos pela API
- [ ] Persistir os vetores com PostgreSQL + pgvector (Docker)
- [ ] Limite mínimo de similaridade nas fontes
- [ ] Testes automatizados
- [ ] Interface web simples

## Autor

**Lucas Silva Santos**
Portfólio: [lucassilvasantos2207-svg.github.io](https://lucassilvasantos2207-svg.github.io)
