package com.br.Entity;

import com.br.Enums.Role;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Membro da equipe. Nome, email, senha e cargo ficam em Usuario. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table (name = "funcionario")
public class Funcionario {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @OneToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(nullable = true, updatable = true)
    private LocalDate dataNascimento;

    @Column(unique = true, length = 11)
    private String cpf;

    @Column(unique = true, length = 11)
    private String telefone;

    // Atalhos de leitura; para alterar, use getUsuario()
    public String getNome() {
        return usuario != null ? usuario.getNome() : null;
    }

    public String getEmail() {
        return usuario != null ? usuario.getEmail() : null;
    }

    public Role getRole() {
        return usuario != null ? usuario.getRole() : null;
    }
}
