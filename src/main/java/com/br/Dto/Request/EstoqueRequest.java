package com.br.Dto.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Na atualização, justificativa e data ausentes ficam como estão. */
public record EstoqueRequest(
    @NotBlank(message = "O nome do item é obrigatório.")
    String nome,

    @NotNull(message = "A quantidade é obrigatória.")
    Integer quantidade,

    String justificativa,
    String data
) {
}
