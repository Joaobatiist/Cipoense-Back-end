package com.br.Dto.Request;

import com.br.Enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CadastrarFuncionarioRequest(
    @NotBlank(message = "O nome é obrigatório.")
    String nome,

    @NotBlank(message = "O email é obrigatório.")
    String email,

    @NotBlank(message = "A senha é obrigatória.")
    String senha,

    LocalDate dataNascimento,
    String cpf,
    String telefone,

    @NotNull(message = "O cargo é obrigatório.")
    Role role
) {
}
