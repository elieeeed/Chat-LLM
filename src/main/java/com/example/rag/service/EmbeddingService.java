package com.example.rag.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

@Service
public class EmbeddingService {
  private final WebClient ollama;
  private final String model;
  private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

  public EmbeddingService(@org.springframework.beans.factory.annotation.Qualifier("ollamaClient") WebClient ollamaClient,
                          @Value("${rag.embed-model}") String embedModel) {
    this.ollama = ollamaClient;
    this.model = embedModel.trim();
  }

  public Mono<Void> ensureModelPresent() {
    return ollama.get()
            .uri("/api/tags")
            .retrieve()
            .bodyToMono(JsonNode.class)
            .map(resp -> {
              List<String> names = new ArrayList<>();
              if (resp != null && resp.has("models")) {
                for (JsonNode n : resp.get("models")) {
                  names.add(n.get("name").asText());
                }
              }
              return names;
            })
            .flatMap(names -> {
              String base = model.split(":")[0];
              boolean ok = names.stream()
                      .anyMatch(n -> n.equals(model) || n.split(":")[0].equals(base));

              if (!ok) {
                return Mono.error(new RuntimeException(
                        "Embedding model \"" + model + "\" not present in Ollama. Installed: " + names
                ));
              }
              return Mono.empty();
            });
  }

  public Mono<List<Double>> embedOne(String text) {
    return ensureModelPresent()
            .then(
                    ollama.post()
                            .uri("/api/embeddings")
                            .bodyValue(Map.of("model", model, "prompt", text))
                            .retrieve()
                            .bodyToMono(JsonNode.class)
            )
            .map(this::extractVector)
            .flatMap(vec -> {
              if (vec == null || vec.isEmpty()) {
                return Mono.error(new RuntimeException("Unexpected embedding response"));
              }
              return Mono.just(vec);
            });
  }

  public Mono<List<List<Double>>> embedMany(List<String> texts) {
    return Flux.fromIterable(texts)
            .filter(t -> t != null && !t.trim().isEmpty())
            .flatMap(this::embedOne)
            .collectList();
  }

  private List<Double> extractVector(JsonNode node) {
    if (node == null) return null;
    if (node.has("embedding") && node.get("embedding").isArray()) {
      List<Double> v = new ArrayList<>();
      for (JsonNode n : node.get("embedding")) v.add(n.asDouble());
      if (!v.isEmpty()) return v;
    }
    if (node.has("embeddings") && node.get("embeddings").isArray() && node.get("embeddings").get(0).isArray()) {
      List<Double> v = new ArrayList<>();
      for (JsonNode n : node.get("embeddings").get(0)) v.add(n.asDouble());
      if (!v.isEmpty()) return v;
    }
    // fallback: first numeric array anywhere (depth-limited)
    return findFirstNumericArray(node, 0);
  }

  private List<Double> findFirstNumericArray(JsonNode n, int depth) {
    if (n == null || depth > 6) return null;
    if (n.isArray()) {
      boolean numeric = true;
      for (JsonNode el : n) if (!el.isNumber()) { numeric = false; break; }
      if (numeric) {
        List<Double> v = new ArrayList<>();
        for (JsonNode el : n) v.add(el.asDouble());
        return v;
      }
    }
    if (n.isObject()) {
      Iterator<String> it = n.fieldNames();
      while (it.hasNext()) {
        List<Double> got = findFirstNumericArray(n.get(it.next()), depth + 1);
        if (got != null && !got.isEmpty()) return got;
      }
    }
    return null;
  }

  private String keysOf(JsonNode n) {
    if (n == null) return "(null)";
    if (!n.isObject()) return n.toString();
    List<String> ks = new ArrayList<>();
    n.fieldNames().forEachRemaining(ks::add);
    return String.join(", ", ks);
  }
}
