package com.br.Repository;

import com.br.Entity.RelatorioTaticoPsicologico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RelatorioTaticoPsicologicoRepository extends JpaRepository<RelatorioTaticoPsicologico, UUID> {
}
