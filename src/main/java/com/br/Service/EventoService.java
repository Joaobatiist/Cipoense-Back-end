package com.br.Service;

import com.br.Dto.Request.EscalacaoRequest;
import com.br.Dto.Request.EventoRequest;
import com.br.Dto.Response.AtletaResumoResponse;
import com.br.Dto.Response.EventoResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.Evento;
import com.br.Enums.StatusAtleta;
import com.br.Enums.SubDivisao;
import com.br.Repository.AtletaRepository;
import com.br.Repository.EventoRepository;
import com.br.Security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Eventos e escalação. */
@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final AtletaRepository atletaRepository;

    public EventoService(EventoRepository eventoRepository, AtletaRepository atletaRepository) {
        this.eventoRepository = eventoRepository;
        this.atletaRepository = atletaRepository;
    }

    /** A equipe vê todos; o atleta, só os da subdivisão dele e aqueles em que foi escalado. */
    @Transactional(readOnly = true)
    public List<EventoResponse> listar(CustomUserDetails usuario) {
        List<Evento> eventos = usuario.isAtleta()
                ? eventoRepository.findVisiveisParaAtleta(usuario.getId())
                : eventoRepository.findAll();
        return eventos.stream().map(EventoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse buscarPorId(UUID id, CustomUserDetails usuario) {
        return listar(usuario).stream()
                .filter(evento -> evento.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Evento não encontrado."));
    }

    @Transactional
    public EventoResponse cadastrar(EventoRequest request) {
        Evento evento = new Evento();
        preencher(evento, request);
        return EventoResponse.de(eventoRepository.save(evento));
    }

    /** Não mexe na escalação nem nas presenças. */
    @Transactional
    public EventoResponse atualizar(UUID id, EventoRequest request) {
        Evento evento = buscarEntidade(id);
        preencher(evento, request);
        return EventoResponse.de(evento);
    }

    @Transactional
    public void deletar(UUID id) {
        eventoRepository.delete(buscarEntidade(id));
    }

    /** Atletas ativos da subdivisão do evento. */
    @Transactional(readOnly = true)
    public List<AtletaResumoResponse> listarElegiveis(UUID eventoId) {
        SubDivisao subDivisao = buscarEntidade(eventoId).getSubDivisao();
        return atletaRepository.findAllBySubDivisaoAndStatus(subDivisao, StatusAtleta.ATIVO).stream()
                .map(a -> new AtletaResumoResponse(a.getId(), a.getNome(), a.getSubDivisao(), a.getPosicao(), a.getEmail()))
                .toList();
    }

    @Transactional
    public EventoResponse escalar(UUID eventoId, UUID atletaId) {
        Evento evento = buscarEntidade(eventoId);
        evento.getAtletasEscalados().add(buscarAtleta(atletaId));
        return EventoResponse.de(evento);
    }

    @Transactional
    public EventoResponse removerEscalado(UUID eventoId, UUID atletaId) {
        Evento evento = buscarEntidade(eventoId);
        evento.getAtletasEscalados().remove(buscarAtleta(atletaId));
        return EventoResponse.de(evento);
    }

    /** Troca a escalação inteira pela lista recebida. */
    @Transactional
    public void definirEscalacao(UUID eventoId, EscalacaoRequest request) {
        Evento evento = buscarEntidade(eventoId);
        Set<UUID> ids = new HashSet<>(request.atletasIds());
        List<Atleta> atletas = atletaRepository.findAllById(ids);
        if (atletas.size() != ids.size()) {
            throw new IllegalArgumentException("Um ou mais atletas não foram encontrados.");
        }
        evento.getAtletasEscalados().clear();
        evento.getAtletasEscalados().addAll(atletas);
    }

    private static void preencher(Evento evento, EventoRequest request) {
        evento.setData(request.data());
        evento.setDescricao(request.descricao());
        evento.setProfessor(request.professor());
        evento.setLocal(request.local());
        evento.setHorario(request.horario());
        if (request.subDivisao() != null) evento.setSubDivisao(request.subDivisao());
    }

    private Evento buscarEntidade(UUID id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Evento não encontrado."));
    }

    private Atleta buscarAtleta(UUID id) {
        return atletaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Atleta não encontrado."));
    }
}
