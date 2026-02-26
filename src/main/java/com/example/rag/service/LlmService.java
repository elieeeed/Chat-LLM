package com.example.rag.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
public class LlmService {
  private final WebClient ollama;
  private final String light;
  private final String heavy;
  private final String def;

  public LlmService(@org.springframework.beans.factory.annotation.Qualifier("ollamaClient") WebClient ollama,
                    @Value("${rag.chat-model-light}") String lightModel,
                    @Value("${rag.chat-model-heavy}") String heavyModel,
                    @Value("${rag.chat-model-default}") String defaultModel) {
    this.ollama = ollama;
    this.light = lightModel.trim();
    this.heavy = heavyModel.trim();
    this.def = defaultModel.trim();
  }

  private String pickModel(String selector) {
    if (selector == null) return def;

    switch (selector.toLowerCase()) {
      case "light": return light;
      case "heavy": return heavy;
      default: return selector;
    }
  }

  private Mono<Void> ensureModelInstalled(String model) {
    if (model.contains("${")) {
      return Mono.error(new IllegalArgumentException("Unexpanded model placeholder: " + model));
    }

    return ollama.get()
            .uri("/api/tags")
            .retrieve()
            .bodyToMono(JsonNode.class)
            .flatMap(tags -> {
              if (tags == null || !tags.has("models")) {
                return Mono.error(new RuntimeException("Cannot read installed models from Ollama"));
              }

              String base = model.split(":")[0];
              boolean found = false;

              for (JsonNode n : tags.get("models")) {
                String name = n.path("name").asText();
                if (name.equals(model) || name.split(":")[0].equals(base)) {
                  found = true;
                  break;
                }
              }

              if (!found) {
                return Mono.error(new RuntimeException("Model not installed: " + model));
              }

              return Mono.empty(); // success
            });
  }

  public Mono<String> chat(String system, String user, String selector) {
    String model = pickModel(selector);

    Map<String, Object> body = Map.of(
            "model", model,
            "messages", List.of(
                    Map.of("role", "system", "content", system),
                    Map.of("role", "user", "content", user)
            ),
            "stream", false
    );

    return ensureModelInstalled(model)
            .then(
                    ollama.post()
                            .uri("/api/chat")
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(JsonNode.class)
            )
            .map(resp -> {
              if (resp == null) return "";

              if (resp.has("message") && resp.path("message").has("content")) {
                return resp.path("message").path("content").asText();
              }

              if (resp.has("response")) {
                return resp.path("response").asText();
              }

              if (resp.has("choices")
                      && resp.get("choices").isArray()
                      && resp.get("choices").size() > 0
                      && resp.get("choices").get(0).has("message")) {

                return resp.get("choices").get(0).get("message").path("content").asText();
              }

              return "";
            });
  }
}
