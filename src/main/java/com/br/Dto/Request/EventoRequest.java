package com.br.Dto.Request;

import com.br.Enums.SubDivisao;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EventoRequest(
    @NotNull(message = "A data do evento é obrigatória.")
    LocalDate data,
    String descricao,
    String professor,
    String local,
    String horario,
    SubDivisao subDivisao
) {
}
