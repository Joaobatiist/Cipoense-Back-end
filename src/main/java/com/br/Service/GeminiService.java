package com.br.Service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/** Cliente da API do Google Gemini. */
@Service
public class GeminiService {

    private final WebClient webClient;
    private final String modelo;

    public GeminiService(WebClient.Builder webClientBuilder,
                         @Value("${gemini.api.key}") String chave,
                         @Value("${gemini.api.baseurl}") String baseUrl,
                         @Value("${gemini.api.model}") String modelo) {
        // Chave no cabeçalho: na URL ela acabaria em logs e mensagens de erro
        this.webClient = webClientBuilder.baseUrl(baseUrl).defaultHeader("x-goog-api-key", chave).build();
        this.modelo = modelo;
    }

    /** Espera a resposta da IA. Lança exceção se a chamada falhar ou vier sem texto. */
    public String gerarTexto(String prompt) {
        Map<String, Object> corpo = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 2048,
                        "topP", 0.9,
                        "topK", 40));

        JsonNode resposta = webClient.post()
                .uri("/models/{modelo}:generateContent", modelo)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(corpo)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        JsonNode texto = resposta == null ? null : resposta.at("/candidates/0/content/parts/0/text");
        if (texto == null || !texto.isTextual()) {
            throw new IllegalStateException("Resposta da IA sem texto.");
        }
        return texto.asText();
    }
}
