package com.br.Dto.Request;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Subdivisão e posição não vêm do front: são copiadas do cadastro do atleta. */
public record RelatorioAvaliacaoGeralRequest(
    @NotNull(message = "O ID do atleta é obrigatório.")
    UUID atletaId,

    String userName,

    @NotNull(message = "A data da avaliação é obrigatória.")
    LocalDate dataAvaliacao,

    @NotNull(message = "O período de treino é obrigatório.")
    String periodoTreino,

    String feedbackTreinador,

    String feedbackAvaliador,

    String pontosFortes,

    String pontosFracos,

    String areasAprimoramento,

    String metasObjetivos,

    @Valid
    @NotNull(message = "Os dados de desempenho são obrigatórios.")
    RelatorioDesempenhoRequest relatorioDesempenho,

    @Valid
    @NotNull(message = "Os dados táticos/psicológicos são obrigatórios.")
    RelatorioTaticoPsicologicoRequest relatorioTaticoPsicologico
) {
}
