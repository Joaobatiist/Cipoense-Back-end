package com.br.Dto.Response;

import java.util.UUID;

/** Opção na escolha de destinatários de um comunicado. */
public record UsuarioResumoResponse(
    UUID id,
    String nome,
    String tipo
) {
}
