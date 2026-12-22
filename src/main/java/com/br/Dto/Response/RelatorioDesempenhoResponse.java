package com.br.Dto.Response;

import com.br.Entity.RelatorioDesempenho;

import java.util.UUID;

public record RelatorioDesempenhoResponse(
    UUID id,
    int controle,
    int recepcao,
    int dribles,
    int passe,
    int tiro,
    int cruzamento,
    int giro,
    int manuseioDeBola,
    int forcaChute,
    int gerenciamentoDeGols,
    int jogoOfensivo,
    int jogoDefensivo
) {
    public static RelatorioDesempenhoResponse de(RelatorioDesempenho entity) {
        if (entity == null) return null;
        return new RelatorioDesempenhoResponse(
                entity.getId(),
                entity.getControle(),
                entity.getRecepcao(),
                entity.getDribles(),
                entity.getPasse(),
                entity.getTiro(),
                entity.getCruzamento(),
                entity.getGiro(),
                entity.getManuseioDeBola(),
                entity.getForcaChute(),
                entity.getGerenciamentoDeGols(),
                entity.getJogoOfensivo(),
                entity.getJogoDefensivo()
        );
    }
}
