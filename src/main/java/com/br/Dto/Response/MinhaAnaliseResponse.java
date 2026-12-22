package com.br.Dto.Response;

import java.time.LocalDateTime;

/** Visão do atleta: só a última análise dele, sem o prompt. Sem análise, dataAnalise é null. */
public record MinhaAnaliseResponse(
    String atletaEmail,
    String nomeAtleta,
    String analiseDesempenhoIA,
    LocalDateTime dataAnalise
) {
}
