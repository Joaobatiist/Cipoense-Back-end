package com.br.Dto.Response;

import java.util.UUID;

public record PresencaResponse(
    UUID id,
    UUID atletaId,
    String nome,
    Boolean presenca,
    UUID eventoId,
    String eventoDescricao
) {
}
