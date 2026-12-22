package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Notas táticas e psicológicas (1 a 5) de uma avaliação. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "relatorio_tatico")
public class RelatorioTaticoPsicologico {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relatorio_avaliacao_geral_id", unique = true, nullable = false)
    private RelatorioAvaliacaoGeral relatorioAvaliacaoGeral;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atleta_id", nullable = false)
    private Atleta atleta;

    @Column(name="esportividade")
    private int esportividade;

    @Column(name="disciplina")
    private int disciplina;

    @Column(name="foco")
    private int foco;

    @Column(name="confianca")
    private int confianca;

    @Column(name="tomada_de_decisoes")
    private int tomadaDecisoes;

    @Column(name="compromisso")
    private int compromisso;

    @Column(name="lideranca")
    private int lideranca;

    @Column(name="trabalho_em_equipe")
    private int trabalhoEmEquipe;

    @Column(name="atributos_fisicos")
    private int atributosFisicos;

    @Column(name="atuar_sob_pressao")
    private int atuarSobPressao;
}
