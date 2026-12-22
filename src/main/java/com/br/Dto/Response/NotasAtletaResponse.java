package com.br.Dto.Response;

import java.time.LocalDate;
import java.util.UUID;

/** Notas de uma avaliação, com o atleta a que pertencem. */
public record NotasAtletaResponse<T>(
    UUID atletaId,
    String nomeAtleta,
    LocalDate dataAvaliacao,
    T notas
) {
}
