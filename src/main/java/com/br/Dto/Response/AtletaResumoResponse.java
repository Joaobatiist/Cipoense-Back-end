package com.br.Dto.Response;

import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;

import java.util.UUID;

public record AtletaResumoResponse(
    UUID id,
    String nomeCompleto,
    String subDivisao,
    Posicao posicao,
    String email,
    String foto
) {
    /** Usado pela consulta em AtletaRepository, que traz a subdivisão como enum. */
    public AtletaResumoResponse(UUID id, String nomeCompleto, SubDivisao subDivisao, Posicao posicao, String email) {
        this(id, nomeCompleto, subDivisao != null ? subDivisao.name() : null, posicao, email, null);
    }
}
