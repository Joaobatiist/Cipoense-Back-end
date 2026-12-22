package com.br;

import com.br.Dto.Request.CadastrarFuncionarioRequest;
import com.br.Enums.Role;
import com.br.Security.CustomUserDetails;
import com.br.Service.FuncionarioService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Apoio dos testes: sobe a aplicação com banco em memória, cria usuários e faz requisições como eles. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class IntegracaoTest {

    private static final CustomUserDetails SISTEMA =
            new CustomUserDetails(UUID.randomUUID(), "sistema", "-", "Sistema", Role.SUPERVISOR);

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired FuncionarioService funcionarios;

    String supervisor;
    String tecnico;

    @BeforeEach
    void equipe() throws Exception {
        supervisor = novoFuncionario(Role.SUPERVISOR);
        tecnico = novoFuncionario(Role.TECNICO);
    }

    JsonNode cadastrar(String email, String cpfResponsavel) throws Exception {
        return json.readTree(mvc.perform(corpo(post("/api/cadastro"), supervisor, ficha(email, cpfResponsavel)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    static Map<String, Object> ficha(String email, String cpfResponsavel) {
        return Map.ofEntries(
                Map.entry("nome", "Atleta Teste"), Map.entry("email", email), Map.entry("senha", "123456"),
                Map.entry("roles", "ATLETA"), Map.entry("cpf", cpf()),
                Map.entry("endereco", "Rua A"), Map.entry("dataNascimento", "2014-05-10"),
                Map.entry("subDivisao", "SUB_12"), Map.entry("posicao", "GOLEIRO"),
                Map.entry("massa", "40.5"), Map.entry("altura", "1.5"),
                Map.entry("alergias", "Nenhuma"), Map.entry("escola", "Escola A"),
                Map.entry("responsavel", Map.of("nome", "Responsável", "telefone", "79999990000",
                        "email", "pai@teste.com", "cpf", cpfResponsavel)));
    }

    String novoFuncionario(Role role) throws Exception {
        String email = email();
        novoFuncionario(role, email);
        return login(email);
    }

    UUID novoFuncionario(Role role, String email) {
        return funcionarios.cadastrar(new CadastrarFuncionarioRequest("Equipe " + role, email, "123456",
                LocalDate.of(1990, 1, 1), cpf(), null, role), SISTEMA).id();
    }

    /** Faz a requisição e devolve o JSON, conferindo o status. */
    JsonNode chamar(MockHttpServletRequestBuilder req, String token, Object corpo, int statusEsperado) throws Exception {
        String resposta = mvc.perform(corpo == null ? com(req, token) : corpo(req, token, corpo))
                .andExpect(status().is(statusEsperado)).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return resposta.isEmpty() || !resposta.matches("(?s)\\s*[\\[{].*") ? null : json.readTree(resposta);
    }

    String login(String email) throws Exception {
        return "Bearer " + json.readTree(mvc.perform(corpo(post("/auth/login"), null, Map.of("email", email, "senha", "123456")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("jwt").asText();
    }

    MockHttpServletRequestBuilder corpo(MockHttpServletRequestBuilder req, String token, Object corpo) throws Exception {
        req.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(corpo));
        return token == null ? req : com(req, token);
    }

    static MockHttpServletRequestBuilder com(MockHttpServletRequestBuilder req, String token) {
        return req.header("Authorization", token);
    }

    static String email() {
        return UUID.randomUUID() + "@teste.com";
    }

    static String cpf() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L));
    }
}
