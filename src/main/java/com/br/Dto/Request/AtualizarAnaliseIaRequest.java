package com.br.Dto.Request;

import jakarta.validation.constraints.NotBlank;

/** A equipe só corrige o texto da análise. */
public record AtualizarAnaliseIaRequest(
    @NotBlank(message = "O texto da análise é obrigatório.")
    String respostaIA
) {
}
