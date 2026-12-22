package com.br.Entity.Atleta;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/** Histórico de peso e altura: no máximo uma medida por dia. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "medida_fisica", uniqueConstraints = @UniqueConstraint(columnNames = {"atleta_id", "data_medicao"}))
public class MedidaFisica {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atleta_id", nullable = false)
    private Atleta atleta;

    private Double massa;

    private Double altura;

    @Column(name = "data_medicao", nullable = false)
    private LocalDate dataMedicao;

    public MedidaFisica(Atleta atleta, Double massa, Double altura) {
        this.atleta = atleta;
        this.massa = massa;
        this.altura = altura;
        this.dataMedicao = LocalDate.now();
    }
}
