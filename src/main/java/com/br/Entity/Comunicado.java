package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Mensagem enviada pela equipe a atletas e funcionários. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Comunicado")
public class Comunicado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String assunto;

    private String mensagem;

    private LocalDate data;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "remetenteFuncionario_ID")
    private Funcionario remetenteFuncionario;

    @ManyToMany
    @JoinTable(
            name = "comunicado_destinatario_atletas",
            joinColumns = @JoinColumn(name = "comunicado_id"),
            inverseJoinColumns = @JoinColumn(name = "atleta_id")
    )
    private Set<Atleta> destinatariosAtletas = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "comunicado_destinatario_funcionario",
            joinColumns = @JoinColumn(name = "comunicado_id"),
            inverseJoinColumns = @JoinColumn(name = "funcionario_id")
    )
    private Set<Funcionario> destinatariosFuncionarios = new HashSet<>();
}
