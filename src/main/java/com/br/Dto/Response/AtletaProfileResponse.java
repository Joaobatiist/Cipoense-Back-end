package com.br.Dto.Response;

import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

/**
 * Ficha do atleta. Campos que o usuário logado não pode ver vêm null
 * (quem vê o quê está em AtletaMapper).
 */
@Builder(toBuilder = true)
public record AtletaProfileResponse(
    // Cadastro
    UUID id,
    Integer matricula,
    String nome,
    String email,
    String dataNascimento,
    String cpf,
    String endereco,
    String foto, // Imagem em data URI; só vem ao abrir um atleta, não na lista
    String fotoUrl, // Exige o token no cabeçalho

    // Clube
    SubDivisao subDivisao,
    Posicao posicao,
    Boolean isAptoParaJogar,
    Boolean isencao,

    // Responsável
    String nomeResponsavel,
    String contatoResponsavel,
    String contatoExtra,

    // Saúde e medidas
    Double massa,
    Double altura,
    String tipoSanguineo,
    String alergias,
    String problemaDeSaude,

    // Escola
    String escola,
    String contatoEscola,
    String anoEscolar,
    String horarioDeAula,

    // Arquivos
    String documentoPdfUrl, // Exige o token no cabeçalho
    List<DocumentoDto> documentos
) {
    public record DocumentoDto(
        UUID id,
        String nome,
        String url,
        String tipo
    ) {
    }
}
