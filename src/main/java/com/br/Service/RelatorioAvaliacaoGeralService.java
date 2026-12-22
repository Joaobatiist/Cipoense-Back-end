package com.br.Service;

import com.br.Dto.Request.RelatorioAvaliacaoGeralRequest;
import com.br.Dto.Response.RelatorioAvaliacaoGeralResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.RelatorioAvaliacaoGeral;
import com.br.Entity.RelatorioDesempenho;
import com.br.Entity.RelatorioTaticoPsicologico;
import com.br.Repository.AtletaRepository;
import com.br.Repository.RelatorioAvaliacaoGeralRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Avaliação completa do atleta. Gravar ou alterar gera uma nova análise da IA em segundo plano. */
@Service
public class RelatorioAvaliacaoGeralService {

    private final RelatorioAvaliacaoGeralRepository relatorioAvaliacaoGeralRepository;
    private final AtletaRepository atletaRepository;
    private final ApplicationEventPublisher eventos;

    public RelatorioAvaliacaoGeralService(RelatorioAvaliacaoGeralRepository relatorioAvaliacaoGeralRepository,
                                          AtletaRepository atletaRepository,
                                          ApplicationEventPublisher eventos) {
        this.relatorioAvaliacaoGeralRepository = relatorioAvaliacaoGeralRepository;
        this.atletaRepository = atletaRepository;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<RelatorioAvaliacaoGeralResponse> listar() {
        return relatorioAvaliacaoGeralRepository.findAll().stream()
                .map(RelatorioAvaliacaoGeralResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public RelatorioAvaliacaoGeralResponse buscarPorId(UUID id) {
        return RelatorioAvaliacaoGeralResponse.de(buscarEntidade(id));
    }

    @Transactional
    public RelatorioAvaliacaoGeralResponse cadastrar(RelatorioAvaliacaoGeralRequest request) {
        Atleta atleta = atletaRepository.findById(request.atletaId())
                .orElseThrow(() -> new EntityNotFoundException("Atleta não encontrado."));

        RelatorioAvaliacaoGeral relatorio = new RelatorioAvaliacaoGeral();
        relatorio.setAtleta(atleta);
        // Ficam registradas como eram no dia da avaliação
        relatorio.setSubDivisao(atleta.getSubDivisao());
        relatorio.setPosicao(atleta.getPosicao());
        relatorio.setUserName(request.userName());
        preencher(relatorio, request);
        return salvar(relatorio);
    }

    /** Não troca o atleta nem o avaliador. */
    @Transactional
    public RelatorioAvaliacaoGeralResponse atualizar(UUID id, RelatorioAvaliacaoGeralRequest request) {
        RelatorioAvaliacaoGeral relatorio = buscarEntidade(id);
        preencher(relatorio, request);
        return salvar(relatorio);
    }

    @Transactional
    public void deletar(UUID id) {
        relatorioAvaliacaoGeralRepository.delete(buscarEntidade(id));
    }

    private RelatorioAvaliacaoGeralResponse salvar(RelatorioAvaliacaoGeral relatorio) {
        RelatorioAvaliacaoGeral salvo = relatorioAvaliacaoGeralRepository.save(relatorio);
        if (salvo.getAtleta() != null) {
            eventos.publishEvent(new AvaliacaoSalva(salvo.getAtleta().getId()));
        }
        return RelatorioAvaliacaoGeralResponse.de(salvo);
    }

    private static void preencher(RelatorioAvaliacaoGeral relatorio, RelatorioAvaliacaoGeralRequest request) {
        relatorio.setDataAvaliacao(request.dataAvaliacao());
        relatorio.setPeriodoTreino(request.periodoTreino());
        relatorio.setFeedbackTreinador(request.feedbackTreinador());
        relatorio.setFeedbackAvaliador(request.feedbackAvaliador());
        relatorio.setPontosFortes(request.pontosFortes());
        relatorio.setPontosFracos(request.pontosFracos());
        relatorio.setAreasAprimoramento(request.areasAprimoramento());
        relatorio.setMetasObjetivos(request.metasObjetivos());

        if (relatorio.getRelatorioDesempenho() == null) {
            RelatorioDesempenho desempenho = new RelatorioDesempenho();
            desempenho.setAtleta(relatorio.getAtleta());
            relatorio.setRelatorioDesempenho(desempenho);
        }
        RelatorioDesempenhoService.preencher(relatorio.getRelatorioDesempenho(), request.relatorioDesempenho());

        if (relatorio.getRelatorioTaticoPsicologico() == null) {
            RelatorioTaticoPsicologico tatico = new RelatorioTaticoPsicologico();
            tatico.setAtleta(relatorio.getAtleta());
            relatorio.setRelatorioTaticoPsicologico(tatico);
        }
        RelatorioTaticoPsicologicoService.preencher(
                relatorio.getRelatorioTaticoPsicologico(), request.relatorioTaticoPsicologico());
    }

    private RelatorioAvaliacaoGeral buscarEntidade(UUID id) {
        return relatorioAvaliacaoGeralRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Avaliação não encontrada."));
    }
}
