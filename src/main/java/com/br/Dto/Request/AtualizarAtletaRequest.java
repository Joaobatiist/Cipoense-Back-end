package com.br.Dto.Request;

import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;

/**
 * O que a gestão pode alterar em um atleta.
 * Campo null (ou ausente) não é alterado; texto vazio limpa o campo.
 */
public record AtualizarAtletaRequest(
    String nome,
    String email,
    String dataNascimento, // dd/MM/yyyy ou yyyy-MM-dd
    String cpf,
    String endereco,

    SubDivisao subDivisao,
    Posicao posicao,
    Boolean isAptoParaJogar,
    Boolean isencao,

    String nomeResponsavel,
    String contatoResponsavel,
    String contatoExtra,

    Double massa,
    Double altura,
    String tipoSanguineo,
    String alergias,
    String problemaDeSaude,

    String escola,
    String contatoEscola,
    String anoEscolar,
    String horarioDeAula
) {
}
