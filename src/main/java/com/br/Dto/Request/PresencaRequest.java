package com.br.Dto.Request;

import java.util.UUID;

public record PresencaRequest(
    UUID atletaId,
    UUID eventoId,
    Boolean presente
) {
}
