package com.br.Repository;

import com.br.Entity.Comunicado;
import com.br.Entity.ComunicadoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ComunicadoStatusRepository extends JpaRepository<ComunicadoStatus, UUID> {

    Optional<ComunicadoStatus> findByComunicadoIdAndAtletaId(UUID comunicadoId, UUID atletaId);

    Optional<ComunicadoStatus> findByComunicadoIdAndFuncionarioId(UUID comunicadoId, UUID funcionarioId);

    void deleteByComunicado(Comunicado comunicado);
}
