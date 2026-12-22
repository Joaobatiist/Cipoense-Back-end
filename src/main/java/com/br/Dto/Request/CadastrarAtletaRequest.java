package com.br.Dto.Request;

import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CadastrarAtletaRequest(
    @NotBlank(message = "O nome é obrigatório.")
    String nome,

    @NotBlank(message = "O email é obrigatório.")
    String email,

    @NotBlank(message = "A senha é obrigatória.")
    String senha,

    LocalDate dataNascimento,
    String cpf,
    String endereco,

    SubDivisao subDivisao,
    Posicao posicao,
    Boolean isencao,

    Double massa,
    Double altura,
    String tipoSanguineo,
    String alergias,
    String problemaDeSaude,

    String escola,
    String contatoEscola,
    String anoEscolar,
    String horarioDeAula,

    @Valid
    @NotNull(message = "O responsável é obrigatório.")
    ResponsavelRequest responsavel
) {
    public record ResponsavelRequest(
        @NotBlank(message = "O nome do responsável é obrigatório.")
        String nome,
        String telefone,
        String contatoExtra,
        String email,
        String cpf
    ) {
    }
}
