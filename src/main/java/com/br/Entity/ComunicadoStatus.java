package com.br.Entity;

import com.br.Entity.Atleta.Atleta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Situação de um comunicado para cada destinatário: atleta ou funcionário, nunca os dois. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "comunicado_status_por_usuario")
public class ComunicadoStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comunicado_id")
    private Comunicado comunicado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atleta_id")
    private Atleta atleta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    /** O destinatário tirou o comunicado da própria lista. */
    @Column(nullable = false)
    private boolean ocultado = false;

    public ComunicadoStatus(Comunicado comunicado, Atleta atleta) {
        this.comunicado = comunicado;
        this.atleta = atleta;
    }

    public ComunicadoStatus(Comunicado comunicado, Funcionario funcionario) {
        this.comunicado = comunicado;
        this.funcionario = funcionario;
    }
}
