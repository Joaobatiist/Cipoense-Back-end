package com.br.Security;

import com.br.Enums.Role;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;
import java.util.UUID;

/** Usuário logado. O id é o do Atleta ou do Funcionario, não o de Usuario. */
@Getter
public class CustomUserDetails extends User {

    private final UUID id;
    private final String nome;
    private final Role role;

    public CustomUserDetails(UUID id, String email, String senha, String nome, Role role) {
        super(email, senha, List.of(new SimpleGrantedAuthority(role.name())));
        this.id = id;
        this.nome = nome;
        this.role = role;
    }

    public String getEmail() {
        return getUsername();
    }

    /** Supervisor ou coordenador: veem os dados pessoais e os documentos. */
    public boolean isGestao() {
        return role == Role.SUPERVISOR || role == Role.COORDENADOR;
    }

    public boolean isAtleta() {
        return role == Role.ATLETA;
    }
}
