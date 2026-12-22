package com.br;

import com.br.Service.GeminiService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/** Confere o pedido enviado à IA contra um servidor local. */
class GeminiServiceTest {

    @Test
    void enviaPromptELeOTextoSemExporAChaveNaUrl() throws Exception {
        AtomicReference<String> url = new AtomicReference<>(), chave = new AtomicReference<>(), corpo = new AtomicReference<>();
        HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        servidor.createContext("/", troca -> {
            url.set(troca.getRequestURI().toString());
            chave.set(troca.getRequestHeaders().getFirst("x-goog-api-key"));
            corpo.set(new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] resposta = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Análise\"}]}}]}".getBytes(StandardCharsets.UTF_8);
            troca.getResponseHeaders().add("Content-Type", "application/json");
            troca.sendResponseHeaders(200, resposta.length);
            troca.getResponseBody().write(resposta);
            troca.close();
        });
        servidor.start();
        try {
            GeminiService gemini = new GeminiService(WebClient.builder(), "segredo",
                    "http://localhost:" + servidor.getAddress().getPort() + "/v1beta", "gemini-2.0-flash");
            assertThat(gemini.gerarTexto("Olá")).isEqualTo("Análise");
        } finally {
            servidor.stop(0);
        }
        assertThat(url.get()).isEqualTo("/v1beta/models/gemini-2.0-flash:generateContent");
        assertThat(chave.get()).isEqualTo("segredo");
        assertThat(corpo.get()).contains("\"contents\":[{\"parts\":[{\"text\":\"Olá\"}]}]").contains("\"maxOutputTokens\":2048");
    }
}
