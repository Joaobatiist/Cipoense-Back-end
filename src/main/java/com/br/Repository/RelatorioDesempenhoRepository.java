package com.br.Repository;

import com.br.Entity.RelatorioDesempenho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RelatorioDesempenhoRepository extends JpaRepository<RelatorioDesempenho, UUID> {
}
