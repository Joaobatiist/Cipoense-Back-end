package com.br.Dto.Response;

import java.util.List;
import java.util.UUID;

public record ComunicadoResponse(
    UUID id,
    String assunto,
    String mensagem,
    String dataEnvio, // dd/MM/yyyy, como o front espera
    List<Participante> destinatarios,
    Participante remetente
) {
    /** Atleta ou funcionário, com o cargo em "tipo". */
    public record Participante(
        UUID id,
        String nome,
        String tipo
    ) {
    }
}
