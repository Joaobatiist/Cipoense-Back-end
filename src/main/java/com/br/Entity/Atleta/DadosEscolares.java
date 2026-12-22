package com.br.Entity.Atleta;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Dados da escola do atleta. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "dados_escolares")
public class DadosEscolares {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "escola")
    private String escola;

    @Column(name = "contatoEscola")
    private String contatoEscola;

    @Column(name = "anoEscolar")
    private String anoEscolar;

    @Column(name = "horarioDeAula")
    private String horarioDeAula;
}
