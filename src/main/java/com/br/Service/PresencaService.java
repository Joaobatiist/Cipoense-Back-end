package com.br.Service;

import com.br.Dto.Request.PresencaRequest;
import com.br.Dto.Response.HistoricoPresencaResponse;
import com.br.Dto.Response.PresencaResponse;
import com.br.Entity.Evento;
import com.br.Entity.Presenca;
import com.br.Enums.StatusAtleta;
import com.br.Repository.AtletaRepository;
import com.br.Repository.EventoRepository;
import com.br.Repository.PresencaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Lista de presença dos eventos. */
@Service
public class PresencaService {

    private final PresencaRepository presencaRepository;
    private final AtletaRepository atletaRepository;
    private final EventoRepository eventoRepository;

    public PresencaService(PresencaRepository presencaRepository,
                           AtletaRepository atletaRepository,
                           EventoRepository eventoRepository) {
        this.presencaRepository = presencaRepository;
        this.atletaRepository = atletaRepository;
        this.eventoRepository = eventoRepository;
    }

    /** Grava a presença de cada atleta, ou corrige se já houver. */
    @Transactional
    public void registrar(List<PresencaRequest> presencas) {
        for (PresencaRequest request : presencas) {
            if (request.atletaId() == null || request.eventoId() == null || request.presente() == null) {
                throw new IllegalArgumentException("Informe atleta, evento e presença em todos os itens.");
            }
            Presenca presenca = presencaRepository.findByAtletaIdAndEventoId(request.atletaId(), request.eventoId())
                    .orElseGet(() -> novaPresenca(request));
            presenca.setPresente(request.presente());
            presencaRepository.save(presenca);
        }
    }

    /** Todos os atletas ativos da subdivisão do evento. Quem ainda não foi marcado vem com presenca null. */
    @Transactional(readOnly = true)
    public List<PresencaResponse> listarPorEvento(UUID eventoId) {
        Evento evento = buscarEvento(eventoId);
        Map<UUID, Presenca> presencaPorAtleta = presencaRepository.findByEventoId(eventoId).stream()
                .collect(Collectors.toMap(p -> p.getAtleta().getId(), p -> p, (primeira, repetida) -> primeira));

        return atletaRepository.findAllBySubDivisaoAndStatus(evento.getSubDivisao(), StatusAtleta.ATIVO).stream()
                .map(atleta -> {
                    Presenca presenca = presencaPorAtleta.get(atleta.getId());
                    return new PresencaResponse(
                            presenca != null ? presenca.getId() : null,
                            atleta.getId(),
                            atleta.getNome(),
                            presenca != null ? presenca.getPresente() : null,
                            evento.getId(),
                            evento.getDescricao());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoPresencaResponse> listarHistorico() {
        return presencaRepository.findAll().stream().map(HistoricoPresencaResponse::de).toList();
    }

    private Presenca novaPresenca(PresencaRequest request) {
        Evento evento = buscarEvento(request.eventoId());
        Presenca presenca = new Presenca();
        presenca.setAtleta(atletaRepository.findById(request.atletaId())
                .orElseThrow(() -> new EntityNotFoundException("Atleta não encontrado.")));
        presenca.setEvento(evento);
        presenca.setData(evento.getData());
        return presenca;
    }

    private Evento buscarEvento(UUID id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Evento não encontrado."));
    }
}
