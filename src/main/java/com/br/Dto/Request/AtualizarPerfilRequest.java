package com.br.Dto.Request;

/**
 * O que o próprio atleta pode alterar. Subdivisão, posição, aptidão e isenção são da equipe,
 * por isso nem existem aqui. Campo null não é alterado.
 */
public record AtualizarPerfilRequest(
    String nome,
    String email,
    String dataNascimento, // dd/MM/yyyy ou yyyy-MM-dd
    String contatoResponsavel
) {
}
