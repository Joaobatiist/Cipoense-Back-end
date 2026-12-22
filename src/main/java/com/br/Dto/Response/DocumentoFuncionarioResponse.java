package com.br.Dto.Response;

import java.time.LocalDateTime;
import java.util.UUID;

/** Dados do documento, sem o conteúdo: o PDF só sai pelo download. */
public record DocumentoFuncionarioResponse(
    UUID id,
    String descricao,
    String nomeArquivo,
    LocalDateTime dataUpload
) {
}
