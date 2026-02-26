package com.example.rag.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.*;

@Service
public class VectorService {
  private final WebClient qdrant;
  public final String collection;

  public VectorService(@org.springframework.beans.factory.annotation.Qualifier("qdrantClient") WebClient qdrantClient,
                       @Value("${rag.qdrant-collection}") String collectionName) {
    this.qdrant = qdrantClient;
    this.collection = collectionName.trim();
  }

  public void ensureCollection(int vectorSize) {
    JsonNode exists = qdrant.get().uri("/collections/" + collection)
      .retrieve().bodyToMono(JsonNode.class).onErrorResume(e -> Mono.empty()).block();
    boolean needCreate = (exists == null || !exists.has("result"));
    if (needCreate) {
      Map<String, Object> body = Map.of("vectors", Map.of("size", vectorSize, "distance", "Cosine"));
      qdrant.put().uri("/collections/" + collection)
        .bodyValue(body).retrieve().toBodilessEntity().block();
    }
  }

  public void upsertPoints(List<Point> points) {
    if (points == null || points.isEmpty()) return;
    List<Map<String, Object>> pts = new ArrayList<>();
    for (Point p : points) {
      Map<String, Object> m = new HashMap<>();
      m.put("id", p.id);             // must be int or UUID; we use UUID string
      m.put("vector", p.vector);
      m.put("payload", p.payload);
      pts.add(m);
    }
    Map<String, Object> body = Map.of("points", pts);
    JsonNode resp = qdrant.put().uri("/collections/" + collection + "/points")
      .bodyValue(body).retrieve().bodyToMono(JsonNode.class).block();
    if (resp != null && resp.has("status") && resp.get("status").has("error")) {
      throw new RuntimeException("Qdrant upsert error: " + resp.get("status").get("error").asText());
    }
  }

  public static class Point {
    public String id; // UUID string
    public List<Double> vector;
    public Map<String, Object> payload;
  }
}
