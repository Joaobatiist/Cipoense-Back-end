package com.br.Dto.Request;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ComunicadoRequest(
    String assunto,
    String mensagem,
    LocalDate data,

    // IDs dos destinatários por tipo
    List<UUID> atletasIds,
    List<UUID> coordenadorIds,
    List<UUID> supervisorIds,
    List<UUID> tecnicoIds
) {
}
