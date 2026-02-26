package com.example.rag.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

@Service
public class RagService {
  private final WebClient qdrant;
  private final VectorService vectors;
  private final EmbeddingService embed;
  private final LlmService llm;
  private final int topK;

  public RagService(@org.springframework.beans.factory.annotation.Qualifier("qdrantClient") WebClient qdrantClient,
                    VectorService vectors, EmbeddingService embed, LlmService llm,
                    @Value("${rag.top-k}") int topK) {
    this.qdrant = qdrantClient;
    this.vectors = vectors;
    this.embed = embed;
    this.llm = llm;
    this.topK = topK;
  }

  public Mono<Map<String, Object>> ask(String namespace, String question) {

    return embed.embedOne(question)                               // Mono<List<Double>>
            .flatMap(qvec -> {

              Map<String, Object> body = Map.of(
                      "vector", qvec,
                      "top", topK,
                      "with_payload", true,
                      "with_score", true
              );

              return qdrant.post()
                      .uri("/collections/" + vectors.collection + "/points/search")
                      .bodyValue(body)
                      .retrieve()
                      .bodyToMono(Map.class);                  // Mono<Map>
            })
            .flatMap(resp -> {

              List<Map<String, Object>> results =
                      (List<Map<String, Object>>) resp.getOrDefault("result", List.of());

              StringBuilder ctx = new StringBuilder();
              int i = 1;

              for (Map<String, Object> hit : results) {
                Map payload = (Map) hit.get("payload");
                Double score = (Double) hit.get("score");
                String text = payload != null
                        ? String.valueOf(payload.getOrDefault("text", ""))
                        : "";

                ctx.append("# Doc ").append(i)
                        .append(" (score=").append(score).append("):\n")
                        .append(text).append("\n\n");
                i++;
              }

              String system = """
                        You are a helpful assistant. Answer ONLY using the provided context.
                        If the context is not sufficient, say you don't know.
                        """;

              String userPrompt = "Context:\n" + ctx +
                      "\nQuestion: " + question +
                      "\n\nAnswer concisely and cite the doc numbers in parentheses like (Doc 1, Doc 3).";

              return llm.chat(system, userPrompt, "light")   // YOU MUST expose this in LlmService
                      .map(answer -> Map.of(
                              "answer", answer,
                              "sources", results
                      ));
            });
  }
}
