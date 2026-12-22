package com.br.Dto.Response;

import com.br.Entity.Atleta.Atleta;
import com.br.Entity.RelatorioAvaliacaoGeral;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

public record RelatorioAvaliacaoGeralResponse(
    UUID id,
    UUID atletaId,
    String nomeAtleta,
    String userName,
    String dataAvaliacao, // dd-MM-yyyy, como o front espera
    String periodoTreino,
    String subDivisao,
    String posicao,
    String feedbackTreinador,
    String feedbackAvaliador,
    String pontosFortes,
    String pontosFracos,
    String areasAprimoramento,
    String metasObjetivos,
    RelatorioDesempenhoResponse relatorioDesempenho,
    RelatorioTaticoPsicologicoResponse relatorioTaticoPsicologico
) {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static RelatorioAvaliacaoGeralResponse de(RelatorioAvaliacaoGeral relatorio) {
        Atleta atleta = relatorio.getAtleta();
        return new RelatorioAvaliacaoGeralResponse(
                relatorio.getId(),
                atleta != null ? atleta.getId() : null,
                atleta != null ? atleta.getNome() : "Atleta Desconhecido",
                relatorio.getUserName(),
                relatorio.getDataAvaliacao() != null ? relatorio.getDataAvaliacao().format(DATE_FORMATTER) : null,
                relatorio.getPeriodoTreino(),
                relatorio.getSubDivisao() != null ? relatorio.getSubDivisao().name() : null,
                relatorio.getPosicao() != null ? relatorio.getPosicao().name() : null,
                relatorio.getFeedbackTreinador(),
                relatorio.getFeedbackAvaliador(),
                relatorio.getPontosFortes(),
                relatorio.getPontosFracos(),
                relatorio.getAreasAprimoramento(),
                relatorio.getMetasObjetivos(),
                RelatorioDesempenhoResponse.de(relatorio.getRelatorioDesempenho()),
                RelatorioTaticoPsicologicoResponse.de(relatorio.getRelatorioTaticoPsicologico())
        );
    }
}
