package com.br.Dto.Response;

import com.br.Entity.Funcionario;
import com.br.Enums.Role;

import java.time.LocalDate;
import java.util.UUID;

public record FuncionarioResponse(
    UUID id,
    String nome,
    String email,
    LocalDate dataNascimento,
    String cpf,
    String telefone,
    Role role,
    String uniqueId // cargo_id, usado como chave na lista do front
) {
    /** Visão da gestão. */
    public static FuncionarioResponse completo(Funcionario funcionario) {
        return new FuncionarioResponse(
                funcionario.getId(),
                funcionario.getNome(),
                funcionario.getEmail(),
                funcionario.getDataNascimento(),
                funcionario.getCpf(),
                funcionario.getTelefone(),
                funcionario.getRole(),
                funcionario.getRole() + "_" + funcionario.getId()
        );
    }

    /** Visão do técnico: só o contato dos colegas, sem CPF e data de nascimento. */
    public static FuncionarioResponse contato(Funcionario funcionario) {
        return new FuncionarioResponse(
                funcionario.getId(),
                funcionario.getNome(),
                funcionario.getEmail(),
                null,
                null,
                funcionario.getTelefone(),
                funcionario.getRole(),
                funcionario.getRole() + "_" + funcionario.getId()
        );
    }
}
