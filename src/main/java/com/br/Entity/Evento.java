package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import com.br.Enums.SubDivisao;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;

/** Treino, jogo ou outro compromisso de uma subdivisão. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="eventos")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private LocalDate data;
    private String descricao;
    private String professor;
    private String local;
    private String horario;

    @Enumerated(EnumType.STRING)
    private SubDivisao subDivisao;
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Presenca> presencas = new ArrayList<>();
    @ManyToMany
    @JoinTable(name = "eventos_atletas",
            joinColumns = @JoinColumn(name = "evento_id"),
            inverseJoinColumns = @JoinColumn(name = "atleta_id")
    )
    private Set<Atleta> atletasEscalados = new HashSet<>();
}
