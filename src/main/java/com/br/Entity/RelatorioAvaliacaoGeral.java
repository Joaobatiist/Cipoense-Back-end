package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/** Avaliação do atleta, com as notas de desempenho e tático-psicológicas. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "relatorio_avaliacao_geral")
public class RelatorioAvaliacaoGeral {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atleta_id")
    @Nullable
    private Atleta atleta;

    @Enumerated(EnumType.STRING)
    private SubDivisao subDivisao;

    @Enumerated(EnumType.STRING)
    private Posicao posicao;

    private String userName;

    private LocalDate dataAvaliacao;

    private String periodoTreino;

    @Column(columnDefinition = "TEXT")
    private String feedbackTreinador;

    @Column(columnDefinition = "TEXT")
    private String feedbackAvaliador;

    @Column(columnDefinition = "TEXT")
    private String pontosFortes;

    @Column(columnDefinition = "TEXT")
    private String pontosFracos;

    @Column(columnDefinition = "TEXT")
    private String areasAprimoramento;

    @Column(columnDefinition = "TEXT")
    private String metasObjetivos;

    @OneToOne(mappedBy = "relatorioAvaliacaoGeral", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private RelatorioDesempenho relatorioDesempenho;

    @OneToOne(mappedBy = "relatorioAvaliacaoGeral", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private RelatorioTaticoPsicologico relatorioTaticoPsicologico;

    public void setRelatorioDesempenho(RelatorioDesempenho relatorioDesempenho) {
        if (relatorioDesempenho != null) {
            relatorioDesempenho.setRelatorioAvaliacaoGeral(this);
        }
        this.relatorioDesempenho = relatorioDesempenho;
    }

    public void setRelatorioTaticoPsicologico(RelatorioTaticoPsicologico relatorioTaticoPsicologico) {
        if (relatorioTaticoPsicologico != null) {
            relatorioTaticoPsicologico.setRelatorioAvaliacaoGeral(this);
        }
        this.relatorioTaticoPsicologico = relatorioTaticoPsicologico;
    }
}
