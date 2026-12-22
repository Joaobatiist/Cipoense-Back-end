package com.br.Repository;

import com.br.Entity.Presenca;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PresencaRepository extends JpaRepository<Presenca, UUID> {

    Optional<Presenca> findByAtletaIdAndEventoId(UUID atletaId, UUID eventoId);

    List<Presenca> findByEventoId(UUID eventoId);

    @Override
    @EntityGraph(attributePaths = {"atleta.usuario", "evento"})
    List<Presenca> findAll();
}
