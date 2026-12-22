package com.br;

import com.br.Entity.Atleta.MedidaFisica;
import com.br.Repository.AtletaRepository;
import com.br.Repository.MedidaFisicaRepository;
import com.br.Repository.ResponsavelRepository;
import com.br.Enums.Role;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Cadastro, ficha, arquivos e perfil do atleta. */
class AtletaIntegracaoTest extends IntegracaoTest {

    @Autowired ResponsavelRepository responsaveis;
    @Autowired AtletaRepository atletas;
    @Autowired MedidaFisicaRepository medidas;

    @Test
    void cadastraIrmaosComOMesmoResponsavelESemExporSenha() throws Exception {
        long antes = responsaveis.count();
        String cpfPai = cpf();
        String resposta = cadastrar(email(), cpfPai).toString();
        cadastrar(email(), cpfPai);

        assertThat(responsaveis.count()).isEqualTo(antes + 1);
        assertThat(resposta).doesNotContain("senha").doesNotContain("$2a$");
    }

    @Test
    void recusaEmailRepetidoECamposFaltando() throws Exception {
        String email = email();
        cadastrar(email, cpf());
        mvc.perform(corpo(post("/api/cadastro"), supervisor, ficha(email, cpf())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        mvc.perform(corpo(post("/api/cadastro"), supervisor, Map.of("nome", "X")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
    }

    @Test
    void atualizacaoParcialNaoApagaOResto() throws Exception {
        String id = cadastrar(email(), cpf()).get("id").asText();
        mvc.perform(corpo(put("/api/supervisor/atletas/" + id), supervisor, Map.of("alergias", "Poeira")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alergias").value("Poeira"))
                .andExpect(jsonPath("$.massa").value(40.5))
                .andExpect(jsonPath("$.escola").value("Escola A"))
                .andExpect(jsonPath("$.contatoResponsavel").value("79999990000"));
    }

    @Test
    void guardaHistoricoDeMedidas() throws Exception {
        String id = cadastrar(email(), cpf()).get("id").asText();
        MedidaFisica primeira = medidas.findByAtletaIdOrderByDataMedicaoAsc(UUID.fromString(id)).get(0);
        primeira.setDataMedicao(LocalDate.now().minusMonths(3));
        medidas.save(primeira);

        // Duas mudanças no mesmo dia viram uma medida só
        mvc.perform(corpo(put("/api/supervisor/atletas/" + id), supervisor, Map.of("massa", 43))).andExpect(status().isOk());
        mvc.perform(corpo(put("/api/supervisor/atletas/" + id), supervisor, Map.of("massa", 42)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.massa").value(42.0));

        mvc.perform(com(get("/api/supervisor/atletas/" + id + "/medidas"), tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].massa").value(40.5))
                .andExpect(jsonPath("$[1].massa").value(42.0))
                .andExpect(jsonPath("$[1].altura").value(1.5));
    }

    @Test
    void tecnicoNaoVeDadosPessoais() throws Exception {
        String id = cadastrar(email(), cpf()).get("id").asText();
        mvc.perform(com(get("/api/supervisor/atletas/" + id), tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alergias").value("Nenhuma"))
                .andExpect(jsonPath("$.cpf").isEmpty())
                .andExpect(jsonPath("$.endereco").isEmpty());
        mvc.perform(com(get("/api/supervisor/atletas"), tecnico)).andExpect(status().isOk());
        mvc.perform(corpo(put("/api/supervisor/atletas/" + id), tecnico, Map.of("nome", "X"))).andExpect(status().isForbidden());
    }

    @Test
    void atletaNaoMudaAPropriaSubdivisao() throws Exception {
        String email = email();
        cadastrar(email, cpf());
        String atleta = login(email);
        mvc.perform(corpo(put("/api/atleta/profile"), atleta, Map.of("nome", "Novo Nome", "subDivisao", "SUB_18")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo Nome"))
                .andExpect(jsonPath("$.nomeResponsavel").value("Responsável"))
                .andExpect(jsonPath("$.subDivisao").value("SUB_12"));
    }

    @Test
    void arquivosSoAbremParaQuemPode() throws Exception {
        String emailDono = email(), emailOutro = email();
        String id = cadastrar(emailDono, cpf()).get("id").asText();
        cadastrar(emailOutro, cpf());
        String dono = login(emailDono), outro = login(emailOutro);

        MockMultipartFile foto = new MockMultipartFile("file", "eu.png", "image/png", new byte[]{1, 2, 3});
        mvc.perform(multipart("/api/atleta/profile/photo").file(foto).header("Authorization", dono)).andExpect(status().isOk());
        mvc.perform(multipart("/api/atleta/profile/photo").file(foto).header("Authorization", dono)).andExpect(status().isOk());
        assertThat(arquivosDe(dono)).isZero(); // foto não entra na lista de documentos

        MockMultipartFile pdf = new MockMultipartFile("file", "rg.pdf", "application/pdf", "conteudo".getBytes());
        String url = json.readTree(mvc.perform(multipart("/api/supervisor/atletas/" + id + "/documento-pdf")
                        .file(pdf).header("Authorization", supervisor)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("url").asText();

        mvc.perform(com(get(url), dono)).andExpect(status().isOk()).andExpect(content().bytes("conteudo".getBytes()));
        mvc.perform(com(get(url), supervisor)).andExpect(status().isOk());
        mvc.perform(com(get(url), outro)).andExpect(status().isNotFound());
        mvc.perform(com(get(url), tecnico)).andExpect(status().isNotFound());
        assertThat(mvc.perform(get(url)).andReturn().getResponse().getStatus()).isEqualTo(401);

        JsonNode ficha = json.readTree(mvc.perform(com(get("/api/supervisor/atletas/" + id), tecnico))
                .andReturn().getResponse().getContentAsString());
        assertThat(ficha.get("foto").asText()).isEqualTo("data:image/png;base64,AQID");
        assertThat(ficha.get("documentoPdfUrl").isNull()).isTrue();
        mvc.perform(com(get(ficha.get("fotoUrl").asText()), tecnico)).andExpect(status().isOk());

        mvc.perform(com(delete("/api/supervisor/atletas/" + id + "/documento-pdf"), novoFuncionario(Role.COORDENADOR)))
                .andExpect(status().isNoContent());
        mvc.perform(com(get(url), supervisor)).andExpect(status().isNotFound());
    }

    @Test
    void excluirInativaEBloqueiaOLogin() throws Exception {
        String email = email();
        String id = cadastrar(email, cpf()).get("id").asText();
        String token = login(email);
        mvc.perform(com(delete("/api/supervisor/atletas/deletar/" + id), supervisor)).andExpect(status().isNoContent());

        assertThat(atletas.findById(UUID.fromString(id))).isPresent();
        assertThat(mvc.perform(com(get("/api/supervisor/atletas"), supervisor)).andReturn().getResponse().getContentAsString())
                .doesNotContain(id);
        mvc.perform(corpo(post("/auth/login"), null, Map.of("email", email, "senha", "123456"))).andExpect(status().isUnauthorized());
        assertThat(mvc.perform(com(get("/api/atleta/profile"), token)).andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void rotasDaEquipeExigemLogin() throws Exception {
        String email = email();
        cadastrar(email, cpf());
        String atleta = login(email);
        for (String rota : List.of("/api/eventos", "/api/comunicados", "/api/relatoriogeral/cadastrar")) {
            assertThat(mvc.perform(corpo(post(rota), null, Map.of())).andReturn().getResponse().getStatus()).isEqualTo(401);
            mvc.perform(corpo(post(rota), atleta, Map.of())).andExpect(status().isForbidden());
        }
    }

    @Test
    void restoDoSistemaContinuaFuncionando() throws Exception {
        String email = email();
        String id = cadastrar(email, cpf()).get("id").asText();
        String evento = json.readTree(mvc.perform(corpo(post("/api/eventos"), tecnico,
                        Map.of("descricao", "Treino", "subDivisao", "SUB_12", "data", "2027-01-10")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asText();
        mvc.perform(corpo(post("/api/presenca/registrar"), tecnico,
                List.of(Map.of("atletaId", id, "eventoId", evento, "presente", true)))).andExpect(status().isOk());
        mvc.perform(com(get("/api/presenca/evento/" + evento), tecnico)).andExpect(status().isOk());
        mvc.perform(com(get("/api/eventos/" + evento + "/elegiveis"), tecnico)).andExpect(status().isOk());
        mvc.perform(corpo(post("/api/comunicados"), tecnico,
                        Map.of("assunto", "Aviso", "mensagem", "Oi", "atletasIds", List.of(id))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.destinatarios[0].nome").value("Atleta Teste"));
        String token = login(email);
        mvc.perform(com(get("/api/comunicados"), token)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(com(get("/api/eventos"), token)).andExpect(status().isOk());
        mvc.perform(com(get("/api/atleta/minha-analise"), token)).andExpect(status().isOk());
        for (String rota : List.of("/api/atletas/listagem", "/api/atletas/subdivisoes", "/api/atletas/posicoes",
                "/api/usuarios-para-comunicado", "/api/funcionarios/listarfuncionarios", "/api/relatoriogeral/listar",
                "/api/analises/atleta/" + email, "/api/presenca/historico")) {
            mvc.perform(com(get(rota), tecnico)).andExpect(status().isOk());
        }
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    // --- Apoio ---

    private int arquivosDe(String token) throws Exception {
        return json.readTree(mvc.perform(com(get("/api/atleta/profile"), token))
                .andReturn().getResponse().getContentAsString()).get("documentos").size();
    }
}
