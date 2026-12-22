package com.br.Repository;

import com.br.Entity.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EventoRepository extends JpaRepository<Evento, UUID> {

    /** Eventos da subdivisão do atleta, mais os de outras em que ele foi escalado. */
    @Query("""
            SELECT e FROM Evento e
            WHERE e.subDivisao = (SELECT a.subDivisao FROM Atleta a WHERE a.id = :atletaId)
               OR :atletaId IN (SELECT x.id FROM e.atletasEscalados x)
            """)
    List<Evento> findVisiveisParaAtleta(@Param("atletaId") UUID atletaId);
}
