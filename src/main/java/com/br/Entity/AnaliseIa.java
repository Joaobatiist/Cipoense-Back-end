package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/** Análise de desempenho gerada pela IA a partir das avaliações do atleta. */
@Getter
@Setter
@Table
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class AnaliseIa {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // O vínculo é pelo atleta; o email é só o da época da análise
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atleta_id")
    private Atleta atleta;

    @Column(name = "atleta_email", nullable = false)
    private String atletaEmail;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String prompt;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String respostaIA;

    @Column(name = "data_analise", nullable = false)
    private LocalDateTime dataAnalise;

    // Construtor manual para a lógica do GeminiService
    public AnaliseIa(Atleta atleta, String atletaEmail, String prompt, String respostaIA) {
        this.atleta = atleta;
        this.atletaEmail = atletaEmail;
        this.prompt = prompt;
        this.respostaIA = respostaIA;
        this.dataAnalise = LocalDateTime.now();
    }
}
