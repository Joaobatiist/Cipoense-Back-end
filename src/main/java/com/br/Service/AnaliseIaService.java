package com.br.Service;

import com.br.Dto.Request.AtualizarAnaliseIaRequest;
import com.br.Dto.Response.AnaliseIaResponse;
import com.br.Dto.Response.MinhaAnaliseResponse;
import com.br.Entity.AnaliseIa;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.RelatorioAvaliacaoGeral;
import com.br.Repository.AnaliseIaRepository;
import com.br.Repository.RelatorioAvaliacaoGeralRepository;
import com.br.Security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Análises de desempenho feitas pela IA. */
@Service
public class AnaliseIaService {

    private static final Logger logger = LoggerFactory.getLogger(AnaliseIaService.class);
    private static final String SEM_ANALISE = "Nenhuma análise de desempenho detalhada disponível no momento. "
            + "Converse com seu treinador para iniciar.";

    private final AnaliseIaRepository analiseIaRepository;
    private final RelatorioAvaliacaoGeralRepository relatorioAvaliacaoGeralRepository;
    private final GeminiService geminiService;
    private final TransactionTemplate transacao;

    public AnaliseIaService(AnaliseIaRepository analiseIaRepository,
                            RelatorioAvaliacaoGeralRepository relatorioAvaliacaoGeralRepository,
                            GeminiService geminiService,
                            TransactionTemplate transacao) {
        this.analiseIaRepository = analiseIaRepository;
        this.relatorioAvaliacaoGeralRepository = relatorioAvaliacaoGeralRepository;
        this.geminiService = geminiService;
        this.transacao = transacao;
    }

    /** Roda depois que a avaliação foi gravada: se a IA falhar, a avaliação continua salva. */
    @Async
    @TransactionalEventListener
    public void gerar(AvaliacaoSalva evento) {
        try {
            AnaliseIa analise = transacao.execute(status -> preparar(evento.atletaId()));
            if (analise == null) return;
            // Fora da transação, para não prender uma conexão do banco enquanto a IA responde
            analise.setRespostaIA(geminiService.gerarTexto(analise.getPrompt()));
            analiseIaRepository.save(analise);
        } catch (RuntimeException e) {
            logger.error("Não foi possível gerar a análise do atleta {}", evento.atletaId(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<AnaliseIaResponse> listarPorEmail(String email) {
        return analiseIaRepository.findByAtletaUsuarioEmailOrderByDataAnaliseDesc(email).stream()
                .map(AnaliseIaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public MinhaAnaliseResponse buscarMinhaAnalise(CustomUserDetails usuario) {
        Optional<AnaliseIa> ultima = analiseIaRepository.findFirstByAtletaIdOrderByDataAnaliseDesc(usuario.getId());
        return new MinhaAnaliseResponse(
                usuario.getEmail(),
                usuario.getNome(),
                ultima.map(AnaliseIa::getRespostaIA).orElse(SEM_ANALISE),
                ultima.map(AnaliseIa::getDataAnalise).orElse(null));
    }

    @Transactional
    public AnaliseIaResponse atualizar(UUID id, AtualizarAnaliseIaRequest request) {
        AnaliseIa analise = buscarEntidade(id);
        analise.setRespostaIA(request.respostaIA());
        return AnaliseIaResponse.de(analise);
    }

    @Transactional
    public void deletar(UUID id) {
        analiseIaRepository.delete(buscarEntidade(id));
    }

    /** Null se o atleta não tiver avaliações. */
    private AnaliseIa preparar(UUID atletaId) {
        List<RelatorioAvaliacaoGeral> avaliacoes =
                relatorioAvaliacaoGeralRepository.findAllByAtletaIdOrderByDataAvaliacaoAsc(atletaId);
        if (avaliacoes.isEmpty()) return null;
        Atleta atleta = avaliacoes.get(0).getAtleta();
        return new AnaliseIa(atleta, atleta.getEmail(), AnaliseIaPrompt.montar(atleta.getNome(), avaliacoes), null);
    }

    private AnaliseIa buscarEntidade(UUID id) {
        return analiseIaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Análise não encontrada."));
    }
}
