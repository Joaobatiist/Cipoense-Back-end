package com.br.Repository;

import com.br.Entity.RelatorioAvaliacaoGeral;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RelatorioAvaliacaoGeralRepository extends JpaRepository<RelatorioAvaliacaoGeral, UUID> {

    List<RelatorioAvaliacaoGeral> findAllByAtletaIdOrderByDataAvaliacaoAsc(UUID atletaId);

    @Override
    @EntityGraph(attributePaths = {"atleta.usuario", "relatorioDesempenho", "relatorioTaticoPsicologico"})
    List<RelatorioAvaliacaoGeral> findAll();
}
