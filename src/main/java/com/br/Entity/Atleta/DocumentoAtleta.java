package com.br.Entity.Atleta;

import com.br.Enums.CategoriaDocumento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.UUID;

/** Arquivo do atleta. O conteúdo fica no disco; aqui só o caminho. */
@Getter
@Setter
@Entity
@Table(name = "documento_atleta")
public class DocumentoAtleta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String nome;
    private String url;
    private String tipo; // Extensão: PDF, PNG...
    private String contentType;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'OUTRO'")
    @Column(nullable = false, length = 20)
    private CategoriaDocumento categoria = CategoriaDocumento.OUTRO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atleta_id")
    private Atleta atleta;
}
