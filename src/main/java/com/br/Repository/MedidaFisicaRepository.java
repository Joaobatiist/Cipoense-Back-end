package com.br.Repository;

import com.br.Entity.Atleta.MedidaFisica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedidaFisicaRepository extends JpaRepository<MedidaFisica, UUID> {
    List<MedidaFisica> findByAtletaIdOrderByDataMedicaoAsc(UUID atletaId);
}
