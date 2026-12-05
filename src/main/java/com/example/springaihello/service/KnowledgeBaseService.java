package com.example.springaihello.service;

import com.example.springaihello.dto.GroundedAnswer;
import com.example.springaihello.dto.IngestRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public KnowledgeBaseService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }

    public int ingestDocument(IngestRequest request) {
        Document rawDoc = new Document(
                request.content(),
                Map.of("title", request.title().trim())
        );

        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(List.of(rawDoc));

        vectorStore.add(chunks);
        return chunks.size();
    }

    public GroundedAnswer askKnowledgeBase(String question) {
        List<Document> similarDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .build()
        );

        String context = similarDocs.stream()
                .map(doc -> "Source [" + doc.getMetadata().getOrDefault("title", "Unknown") + "]: " + doc.getText())
                .collect(Collectors.joining("\n\n"));

        return chatClient.prompt()
                .system("""
                        You are an enterprise knowledge assistant.
                        Answer the user's question ONLY using the provided Context below.
                        If the answer is not in the Context, set foundInContext to false and say you don't have that information.
                        
                        Context:
                        """ + (context.isBlank() ? "No documents available." : context))
                .user(question)
                .call()
                .entity(GroundedAnswer.class);
    }
}
