package com.br.Service;

import com.br.Dto.Request.RelatorioDesempenhoRequest;
import com.br.Dto.Response.NotasAtletaResponse;
import com.br.Dto.Response.RelatorioDesempenhoResponse;
import com.br.Entity.RelatorioDesempenho;
import com.br.Repository.RelatorioDesempenhoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Notas de desempenho. São criadas junto com a avaliação geral. */
@Service
public class RelatorioDesempenhoService {

    private final RelatorioDesempenhoRepository relatorioDesempenhoRepository;

    public RelatorioDesempenhoService(RelatorioDesempenhoRepository relatorioDesempenhoRepository) {
        this.relatorioDesempenhoRepository = relatorioDesempenhoRepository;
    }

    @Transactional(readOnly = true)
    public List<NotasAtletaResponse<RelatorioDesempenhoResponse>> listar() {
        return relatorioDesempenhoRepository.findAll().stream()
                .map(relatorio -> new NotasAtletaResponse<>(
                        relatorio.getAtleta().getId(),
                        relatorio.getAtleta().getNome(),
                        relatorio.getRelatorioAvaliacaoGeral().getDataAvaliacao(),
                        RelatorioDesempenhoResponse.de(relatorio)))
                .toList();
    }

    @Transactional
    public RelatorioDesempenhoResponse atualizar(UUID id, RelatorioDesempenhoRequest request) {
        RelatorioDesempenho relatorio = buscarEntidade(id);
        preencher(relatorio, request);
        return RelatorioDesempenhoResponse.de(relatorio);
    }

    @Transactional
    public void deletar(UUID id) {
        relatorioDesempenhoRepository.delete(buscarEntidade(id));
    }

    static void preencher(RelatorioDesempenho relatorio, RelatorioDesempenhoRequest request) {
        relatorio.setControle(request.controle());
        relatorio.setRecepcao(request.recepcao());
        relatorio.setDribles(request.dribles());
        relatorio.setPasse(request.passe());
        relatorio.setTiro(request.tiro());
        relatorio.setCruzamento(request.cruzamento());
        relatorio.setGiro(request.giro());
        relatorio.setManuseioDeBola(request.manuseioDeBola());
        relatorio.setForcaChute(request.forcaChute());
        relatorio.setGerenciamentoDeGols(request.gerenciamentoDeGols());
        relatorio.setJogoOfensivo(request.jogoOfensivo());
        relatorio.setJogoDefensivo(request.jogoDefensivo());
    }

    private RelatorioDesempenho buscarEntidade(UUID id) {
        return relatorioDesempenhoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Relatório não encontrado."));
    }
}
