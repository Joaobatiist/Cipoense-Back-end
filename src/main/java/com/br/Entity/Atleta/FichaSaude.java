package com.br.Entity.Atleta;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Dados de saúde (sensíveis pela LGPD). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ficha_saude")
public class FichaSaude {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tipoSanguineo", length = 10)
    private String tipoSanguineo;

    @Column(name = "alergias")
    private String alergias;

    @Column(name = "problemaDeSaude")
    private String problemaDeSaude;
}
