package com.br.Dto.Request;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/** Lista completa de atletas escalados: substitui a escalação anterior do evento. */
public record EscalacaoRequest(
    @NotNull(message = "Informe os atletas escalados.")
    List<UUID> atletasIds
) {
}
