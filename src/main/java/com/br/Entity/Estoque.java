package com.br.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/** Item do estoque do clube. */
@Entity
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table (name = "Estoque")
public class Estoque {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false)
    private Integer quantidade;
    @Column(nullable = false)
    private String  justificativa;
    private String data;

}
