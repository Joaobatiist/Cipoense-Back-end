package com.br.Repository;

import com.br.Entity.AnaliseIa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnaliseIaRepository extends JpaRepository<AnaliseIa, UUID> {

    Optional<AnaliseIa> findFirstByAtletaIdOrderByDataAnaliseDesc(UUID atletaId);

    /** Pelo email atual do atleta. */
    List<AnaliseIa> findByAtletaUsuarioEmailOrderByDataAnaliseDesc(String email);
}
