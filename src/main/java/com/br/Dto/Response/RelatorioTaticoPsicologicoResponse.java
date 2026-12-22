package com.br.Dto.Response;

import com.br.Entity.RelatorioTaticoPsicologico;

import java.util.UUID;

public record RelatorioTaticoPsicologicoResponse(
    UUID id,
    int esportividade,
    int disciplina,
    int foco,
    int confianca,
    int tomadaDecisoes,
    int compromisso,
    int lideranca,
    int trabalhoEmEquipe,
    int atributosFisicos,
    int atuarSobPressao
) {
    public static RelatorioTaticoPsicologicoResponse de(RelatorioTaticoPsicologico entity) {
        if (entity == null) return null;
        return new RelatorioTaticoPsicologicoResponse(
                entity.getId(),
                entity.getEsportividade(),
                entity.getDisciplina(),
                entity.getFoco(),
                entity.getConfianca(),
                entity.getTomadaDecisoes(),
                entity.getCompromisso(),
                entity.getLideranca(),
                entity.getTrabalhoEmEquipe(),
                entity.getAtributosFisicos(),
                entity.getAtuarSobPressao()
        );
    }
}
