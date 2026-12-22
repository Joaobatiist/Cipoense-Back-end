package com.br;

import com.br.Enums.Role;
import com.br.Service.GeminiService;
import com.fasterxml.jackson.databind.JsonNode;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Avaliações, comunicados, eventos, equipe, documentos e estoque, com foco em quem pode ver o quê. */
class EquipeIntegracaoTest extends IntegracaoTest {

    @MockitoBean GeminiService gemini;

    @Test
    void avaliacaoFicaSalvaMesmoSeAIaFalhar() throws Exception {
        String email = email();
        String atletaId = cadastrar(email, cpf()).get("id").asText();
        when(gemini.gerarTexto(contains("PRIMEIRA"))).thenThrow(new IllegalStateException("IA fora do ar"));
        when(gemini.gerarTexto(contains("SEGUNDA"))).thenReturn("Boa evolução");

        String id = chamar(post("/api/relatoriogeral/cadastrar"), tecnico, avaliacao(atletaId, "PRIMEIRA", 5), 201).get("id").asText();
        JsonNode salva = chamar(get("/api/relatoriogeral/buscarporid/" + id), tecnico, null, 200);
        assertThat(salva.get("dataAvaliacao").asText()).isEqualTo("01-12-2026");
        assertThat(salva.get("subDivisao").asText()).isEqualTo("SUB_12");
        assertThat(salva.at("/relatorioDesempenho/tiro").asInt()).isEqualTo(5);
        assertThat(salva.at("/relatorioTaticoPsicologico/atuarSobPressao").asInt()).isEqualTo(5);

        String atleta = login(email);
        assertThat(chamar(get("/api/atleta/minha-analise"), atleta, null, 200).get("dataAnalise").isNull()).isTrue();

        corrigirAvaliacao(atletaId, id);
        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(chamar(get("/api/atleta/minha-analise"), atleta, null, 200).get("analiseDesempenhoIA").asText())
                        .isEqualTo("Boa evolução"));

        // A equipe corrige o texto; antes a alteração era descartada
        JsonNode analise = chamar(get("/api/analises/atleta/" + email), tecnico, null, 200).get(0);
        chamar(put("/api/analises/Atualizar/" + analise.get("id").asText()), supervisor, Map.of("respostaIA", "Corrigido"), 200);
        assertThat(chamar(get("/api/atleta/minha-analise"), atleta, null, 200).get("analiseDesempenhoIA").asText()).isEqualTo("Corrigido");

        // O atleta não lê relatórios nem o prompt
        chamar(get("/api/relatoriogeral/buscarporid/" + id), atleta, null, 403);
        chamar(get("/api/analises/atleta/" + email), atleta, null, 403);
    }

    /** Altera a avaliação para "SEGUNDA": gera outra análise e grava as notas novas. */
    private void corrigirAvaliacao(String atletaId, String id) throws Exception {
        JsonNode nova = chamar(put("/api/relatoriogeral/" + id), tecnico, avaliacao(atletaId, "SEGUNDA", 2), 200);
        assertThat(nova.at("/relatorioDesempenho/tiro").asInt()).isEqualTo(2);
    }

    @Test
    void notasForaDeUmACincoSaoRecusadas() throws Exception {
        String atletaId = cadastrar(email(), cpf()).get("id").asText();
        assertThat(chamar(post("/api/relatoriogeral/cadastrar"), tecnico, avaliacao(atletaId, "X", 9), 400)
                .get("message").asText()).contains("máximo 5");
    }

    @Test
    @SuppressWarnings("unchecked")
    void notasAvulsasPodemSerCorrigidas() throws Exception {
        String atletaId = cadastrar(email(), cpf()).get("id").asText();
        Map<String, Object> avaliacao = avaliacao(atletaId, "X", 5);
        JsonNode salva = chamar(post("/api/relatoriogeral/cadastrar"), tecnico, avaliacao, 201);
        String notasId = salva.at("/relatorioDesempenho/id").asText();

        Map<String, Object> notas = new HashMap<>((Map<String, Object>) avaliacao.get("relatorioDesempenho"));
        notas.put("tiro", 1);
        chamar(put("/api/relatorios/desempenho/atualizar/" + notasId), tecnico, notas, 200);
        assertThat(chamar(get("/api/relatorios/desempenho/visualizar"), tecnico, null, 200).findValuesAsText("nomeAtleta")).contains("Atleta Teste");
        assertThat(chamar(get("/api/relatorios/tatico/visualizar"), tecnico, null, 200)).isNotEmpty();
        chamar(delete("/api/relatorios/desempenho/deletar/" + notasId), supervisor, null, 204);
        assertThat(chamar(get("/api/relatoriogeral/buscarporid/" + salva.get("id").asText()), tecnico, null, 200)
                .get("relatorioDesempenho").isNull()).isTrue();
    }

    @Test
    void comunicadoSoApareceParaQuemEnviouOuRecebeu() throws Exception {
        String emailDestino = email(), emailOutro = email();
        String destinoId = cadastrar(emailDestino, cpf()).get("id").asText();
        cadastrar(emailOutro, cpf());
        String destino = login(emailDestino), outro = login(emailOutro), emailTecnico = email();
        UUID outroTecnicoId = novoFuncionario(Role.TECNICO, emailTecnico);
        String outroTecnico = login(emailTecnico);

        Map<String, Object> corpo = Map.of("assunto", "Aviso", "mensagem", "Oi", "data", "2026-12-01",
                "atletasIds", List.of(destinoId), "tecnicoIds", List.of(outroTecnicoId));
        JsonNode criado = chamar(post("/api/comunicados"), tecnico, corpo, 201);
        String rota = "/api/comunicados/" + criado.get("id").asText();
        assertThat(criado.get("dataEnvio").asText()).isEqualTo("01/12/2026");
        assertThat(criado.at("/remetente/tipo").asText()).isEqualTo("TECNICO");
        assertThat(criado.get("destinatarios")).hasSize(2);

        chamar(get(rota), destino, null, 200);
        chamar(get(rota), outroTecnico, null, 200);
        chamar(get(rota), outro, null, 404);
        chamar(get(rota), supervisor, null, 404);
        chamar(put(rota), outroTecnico, corpo, 403); // recebeu, mas não enviou
        chamar(put(rota), tecnico, corpo, 200);

        chamar(put("/api/comunicados/ocultar/" + criado.get("id").asText()), destino, null, 204);
        chamar(put("/api/comunicados/ocultar/" + criado.get("id").asText()), outro, null, 404);
        assertThat(chamar(get("/api/comunicados"), destino, null, 200)).isEmpty();
        assertThat(chamar(get("/api/comunicados"), outroTecnico, null, 200)).hasSize(1);
        assertThat(chamar(get("/api/comunicados"), tecnico, null, 200)).hasSize(1);
        chamar(delete(rota), tecnico, null, 403);

        // Quem participa de um comunicado não pode ser excluído
        assertThat(chamar(delete("/api/funcionarios/" + outroTecnicoId), supervisor, null, 409).get("message").asText())
                .contains("em uso");
    }

    @Test
    void editarEventoNaoApagaEscalacaoEAtletaSoVeOsDele() throws Exception {
        String emailSub12 = email();
        String atletaId = cadastrar(emailSub12, cpf()).get("id").asText();
        String atleta = login(emailSub12);
        Map<String, Object> dados = new HashMap<>(Map.of("descricao", "Jogo", "subDivisao", "SUB_18", "data", "2027-01-10"));
        String rota = "/api/eventos/" + chamar(post("/api/eventos"), tecnico, dados, 201).get("id").asText();

        chamar(get(rota), atleta, null, 404); // é da sub-18 e ele não foi escalado
        chamar(put(rota.replace("/eventos/", "/presenca/evento/") + "/escalar"), tecnico, Map.of("atletasIds", List.of(atletaId)), 200);
        chamar(get(rota), atleta, null, 200);

        dados.put("descricao", "Jogo remarcado");
        chamar(put(rota), tecnico, dados, 200);
        JsonNode visto = chamar(get(rota), atleta, null, 200); // continua escalado
        assertThat(visto.get("descricao").asText()).isEqualTo("Jogo remarcado");
        assertThat(visto.has("presencas")).isFalse();
        chamar(delete(rota + "/escalar/" + atletaId), supervisor, null, 200);
        chamar(get(rota), atleta, null, 404);
    }

    @Test
    void tecnicoNaoVeCpfDaEquipeECoordenadorNaoCriaSupervisor() throws Exception {
        String email = email();
        UUID id = novoFuncionario(Role.TECNICO, email);
        String coordenador = novoFuncionario(Role.COORDENADOR);
        UUID supervisorId = novoFuncionario(Role.SUPERVISOR, email());

        assertThat(funcionario(tecnico, id).get("cpf").isNull()).isTrue();
        assertThat(funcionario(tecnico, id).get("dataNascimento").isNull()).isTrue();
        assertThat(funcionario(coordenador, id).get("cpf").asText()).hasSize(11);

        Map<String, Object> dados = Map.of("nome", "Novo", "email", email, "role", "TECNICO", "roles", "TECNICO");
        chamar(put("/api/funcionarios/" + id), coordenador, dados, 200);
        assertThat(funcionario(coordenador, id).get("nome").asText()).isEqualTo("Novo");
        chamar(put("/api/funcionarios/" + id), coordenador, Map.of("nome", "Novo", "email", email, "role", "SUPERVISOR"), 403);
        chamar(delete("/api/funcionarios/" + supervisorId + "?roles=SUPERVISOR"), coordenador, null, 403);
        JsonNode criado = chamar(post("/cadastro/funcionarios"), supervisor,
                Map.of("nome", "Bia", "email", email(), "senha", "123456", "role", "TECNICO"), 201);
        assertThat(criado.toString()).doesNotContain("senha").doesNotContain("$2a$");
        chamar(delete("/api/funcionarios/" + id + "?roles=TECNICO"), coordenador, null, 200);
    }

    @Test
    void documentosDaEquipeListamSemConteudo() throws Exception {
        MockMultipartFile pdf = new MockMultipartFile("file", "ata reunião.pdf", "application/pdf", "conteudo".getBytes());
        String id = json.readTree(mvc.perform(multipart("/api/cadastrar").file(pdf).param("descricao", "Ata")
                        .header("Authorization", supervisor)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asText();

        JsonNode documento = chamar(get("/api/buscar?id=" + id), supervisor, null, 200).get(0);
        assertThat(documento.get("nomeArquivo").asText()).isEqualTo("ata reunião.pdf");
        assertThat(chamar(get("/api/buscar"), supervisor, null, 200).toString()).contains(id).doesNotContain("documentos");
        mvc.perform(com(get("/api/documento/download/" + id), supervisor))
                .andExpect(status().isOk()).andExpect(content().bytes("conteudo".getBytes()));
        mvc.perform(multipart(org.springframework.http.HttpMethod.PUT, "/api/atualizar").param("id", id).param("descricao", "Ata 2")
                .header("Authorization", supervisor)).andExpect(status().isOk()).andExpect(jsonPath("$.descricao").value("Ata 2"));
        chamar(get("/api/buscar"), tecnico, null, 403);
        chamar(get("/api/documento/download/" + id), tecnico, null, 403);
        chamar(delete("/api/apagar/" + id), supervisor, null, 204);
    }

    @Test
    void estoqueAtualizaPeloIdDaRota() throws Exception {
        String id = chamar(post("/api/estoque"), tecnico,
                Map.of("nome", "Bola", "quantidade", 3, "justificativa", "Treino", "data", "01/12/2026"), 201).get("id").asText();
        JsonNode item = chamar(put("/api/estoque/" + id), tecnico, Map.of("nome", "Bola", "quantidade", 5), 200);
        assertThat(item.get("quantidade").asInt()).isEqualTo(5);
        assertThat(item.get("justificativa").asText()).isEqualTo("Treino");
        chamar(put("/api/estoque/" + UUID.randomUUID()), tecnico, Map.of("nome", "X", "quantidade", 1), 404);
        chamar(delete("/api/estoque/" + id), tecnico, null, 204);
    }

    @Test
    void errosNaoExpoemDetalhesERotaDesconhecidaEBloqueada() throws Exception {
        assertThat(chamar(post("/api/eventos"), tecnico, Map.of("data", "abc"), 400).get("message").asText())
                .isEqualTo("Dados em formato inválido.");
        mvc.perform(corpo(post("/auth/login"), null, Map.of("email", "x@x.com", "senha", "errada")))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Credenciais inválidas."));
        chamar(get("/api/rota-sem-regra"), supervisor, null, 403);
    }

    private JsonNode funcionario(String token, UUID id) throws Exception {
        for (JsonNode f : chamar(get("/api/funcionarios/listarfuncionarios"), token, null, 200)) {
            if (f.get("id").asText().equals(id.toString())) return f;
        }
        throw new AssertionError("Funcionário não está na lista");
    }

    private static Map<String, Object> avaliacao(String atletaId, String feedback, int tiro) {
        Map<String, Object> desempenho = new HashMap<>();
        for (String nota : List.of("controle", "recepcao", "dribles", "passe", "cruzamento", "giro", "manuseioDeBola",
                "forcaChute", "gerenciamentoDeGols", "jogoOfensivo", "jogoDefensivo")) desempenho.put(nota, 3);
        desempenho.put("tiro", tiro);
        Map<String, Object> tatico = new HashMap<>();
        for (String nota : List.of("esportividade", "disciplina", "foco", "confianca", "tomadaDecisoes", "compromisso",
                "lideranca", "trabalhoEmEquipe", "atributosFisicos")) tatico.put(nota, 4);
        tatico.put("atuarSobPressao", 5);
        return Map.of("atletaId", atletaId, "userName", "Téc", "dataAvaliacao", "2026-12-01", "periodoTreino", "Manhã",
                "feedbackTreinador", feedback, "relatorioDesempenho", desempenho, "relatorioTaticoPsicologico", tatico);
    }
}
