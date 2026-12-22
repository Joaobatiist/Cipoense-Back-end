package com.br.Dto.Response;

import com.br.Entity.AnaliseIa;

import java.time.LocalDateTime;
import java.util.UUID;

/** Visão da equipe, com o prompt enviado à IA. */
public record AnaliseIaResponse(
    UUID id,
    String atletaEmail,
    String prompt,
    String respostaIA,
    LocalDateTime dataAnalise
) {
    public static AnaliseIaResponse de(AnaliseIa analise) {
        return new AnaliseIaResponse(analise.getId(), analise.getAtletaEmail(), analise.getPrompt(),
                analise.getRespostaIA(), analise.getDataAnalise());
    }
}
