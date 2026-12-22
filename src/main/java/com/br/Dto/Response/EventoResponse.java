package com.br.Dto.Response;

import com.br.Entity.Evento;
import com.br.Enums.SubDivisao;

import java.time.LocalDate;
import java.util.UUID;

public record EventoResponse(
    UUID id,
    LocalDate data,
    String descricao,
    String professor,
    String local,
    String horario,
    SubDivisao subDivisao
) {
    public static EventoResponse de(Evento evento) {
        return new EventoResponse(
                evento.getId(),
                evento.getData(),
                evento.getDescricao(),
                evento.getProfessor(),
                evento.getLocal(),
                evento.getHorario(),
                evento.getSubDivisao()
        );
    }
}
