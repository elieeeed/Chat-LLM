package com.example.rag.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

  @Bean("ollamaClient")
  public WebClient ollamaClient(@Value("${rag.ollama-url}") String base) {
    return WebClient.builder()
        .baseUrl(base)
        .exchangeStrategies(ExchangeStrategies.builder()
          .codecs(c -> c.defaultCodecs().maxInMemorySize(32 * 1024 * 1024))
          .build())
        .build();
  }

  @Bean("qdrantClient")
  public WebClient qdrantClient(@Value("${rag.qdrant-url}") String base) {
    return WebClient.builder()
        .baseUrl(base)
        .exchangeStrategies(ExchangeStrategies.builder()
          .codecs(c -> c.defaultCodecs().maxInMemorySize(32 * 1024 * 1024))
          .build())
        .build();
  }
}
