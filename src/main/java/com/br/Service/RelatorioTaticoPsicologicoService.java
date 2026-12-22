package com.br.Service;

import com.br.Dto.Request.RelatorioTaticoPsicologicoRequest;
import com.br.Dto.Response.NotasAtletaResponse;
import com.br.Dto.Response.RelatorioTaticoPsicologicoResponse;
import com.br.Entity.RelatorioTaticoPsicologico;
import com.br.Repository.RelatorioTaticoPsicologicoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Notas táticas e psicológicas. São criadas junto com a avaliação geral. */
@Service
public class RelatorioTaticoPsicologicoService {

    private final RelatorioTaticoPsicologicoRepository relatorioTaticoPsicologicoRepository;

    public RelatorioTaticoPsicologicoService(RelatorioTaticoPsicologicoRepository relatorioTaticoPsicologicoRepository) {
        this.relatorioTaticoPsicologicoRepository = relatorioTaticoPsicologicoRepository;
    }

    @Transactional(readOnly = true)
    public List<NotasAtletaResponse<RelatorioTaticoPsicologicoResponse>> listar() {
        return relatorioTaticoPsicologicoRepository.findAll().stream()
                .map(relatorio -> new NotasAtletaResponse<>(
                        relatorio.getAtleta().getId(),
                        relatorio.getAtleta().getNome(),
                        relatorio.getRelatorioAvaliacaoGeral().getDataAvaliacao(),
                        RelatorioTaticoPsicologicoResponse.de(relatorio)))
                .toList();
    }

    @Transactional
    public RelatorioTaticoPsicologicoResponse atualizar(UUID id, RelatorioTaticoPsicologicoRequest request) {
        RelatorioTaticoPsicologico relatorio = buscarEntidade(id);
        preencher(relatorio, request);
        return RelatorioTaticoPsicologicoResponse.de(relatorio);
    }

    @Transactional
    public void deletar(UUID id) {
        relatorioTaticoPsicologicoRepository.delete(buscarEntidade(id));
    }

    static void preencher(RelatorioTaticoPsicologico relatorio, RelatorioTaticoPsicologicoRequest request) {
        relatorio.setEsportividade(request.esportividade());
        relatorio.setDisciplina(request.disciplina());
        relatorio.setFoco(request.foco());
        relatorio.setConfianca(request.confianca());
        relatorio.setTomadaDecisoes(request.tomadaDecisoes());
        relatorio.setCompromisso(request.compromisso());
        relatorio.setLideranca(request.lideranca());
        relatorio.setTrabalhoEmEquipe(request.trabalhoEmEquipe());
        relatorio.setAtributosFisicos(request.atributosFisicos());
        relatorio.setAtuarSobPressao(request.atuarSobPressao());
    }

    private RelatorioTaticoPsicologico buscarEntidade(UUID id) {
        return relatorioTaticoPsicologicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Relatório não encontrado."));
    }
}
