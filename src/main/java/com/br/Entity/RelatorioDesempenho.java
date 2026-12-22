package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Notas técnicas (1 a 5) de uma avaliação. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "relatorio_tecnico")
public class RelatorioDesempenho {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relatorio_avaliacao_geral_id", unique = true, nullable = false)
    private RelatorioAvaliacaoGeral relatorioAvaliacaoGeral;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atleta_id", nullable = false)
    private Atleta atleta;

    @Column(name="controle")
    private int controle;

    @Column(name="recepcao")
    private int recepcao;

    @Column(name="dribles")
    private int dribles;

    @Column(name="passe")
    private int passe;

    @Column(name="tiro")
    private int tiro;

    @Column(name="cruzamento")
    private int cruzamento;

    @Column(name="giro")
    private int giro;

    @Column(name="manuseio_de_bola")
    private int manuseioDeBola;

    @Column(name="forca_chute")
    private int forcaChute;

    @Column(name="gerenciamento_de_gols")
    private int gerenciamentoDeGols;

    @Column(name="jogo_ofensivo")
    private int jogoOfensivo;

    @Column(name="jogo_defensivo")
    private int jogoDefensivo;
}
