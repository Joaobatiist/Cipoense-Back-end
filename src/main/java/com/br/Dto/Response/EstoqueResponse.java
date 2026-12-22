package com.br.Dto.Response;

import com.br.Entity.Estoque;

import java.util.UUID;

public record EstoqueResponse(
    UUID id,
    String nome,
    Integer quantidade,
    String justificativa,
    String data
) {
    public static EstoqueResponse de(Estoque item) {
        return new EstoqueResponse(
                item.getId(), item.getNome(), item.getQuantidade(), item.getJustificativa(), item.getData());
    }
}
