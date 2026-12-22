package com.br.Repository;

import com.br.Entity.Comunicado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ComunicadoRepository extends JpaRepository<Comunicado, UUID> {

    /** Recebidos pelo atleta e que ele não ocultou, do mais novo para o mais antigo. */
    @Query("""
            SELECT c FROM Comunicado c
            WHERE :atletaId IN (SELECT a.id FROM c.destinatariosAtletas a)
              AND NOT EXISTS (SELECT 1 FROM ComunicadoStatus s
                              WHERE s.comunicado = c AND s.atleta.id = :atletaId AND s.ocultado = true)
            ORDER BY c.data DESC
            """)
    List<Comunicado> findVisiveisParaAtleta(@Param("atletaId") UUID atletaId);

    /** Enviados pelo funcionário, mais os recebidos que ele não ocultou. */
    @Query("""
            SELECT c FROM Comunicado c
            WHERE c.remetenteFuncionario.id = :funcionarioId
               OR (:funcionarioId IN (SELECT f.id FROM c.destinatariosFuncionarios f)
                   AND NOT EXISTS (SELECT 1 FROM ComunicadoStatus s
                                   WHERE s.comunicado = c AND s.funcionario.id = :funcionarioId AND s.ocultado = true))
            ORDER BY c.data DESC
            """)
    List<Comunicado> findVisiveisParaFuncionario(@Param("funcionarioId") UUID funcionarioId);
}
