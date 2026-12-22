package com.br.Dto.Response;

import com.br.Entity.Presenca;

import java.time.LocalDate;
import java.util.UUID;

public record HistoricoPresencaResponse(
    UUID id,
    LocalDate data,
    Boolean presente,
    UUID atletaId,
    String nomeAtleta,
    UUID eventoId,
    String eventoDescricao
) {
    public static HistoricoPresencaResponse de(Presenca presenca) {
        return new HistoricoPresencaResponse(
                presenca.getId(),
                presenca.getData(),
                presenca.getPresente(),
                presenca.getAtleta().getId(),
                presenca.getAtleta().getNome(),
                presenca.getEvento().getId(),
                presenca.getEvento().getDescricao()
        );
    }
}
