package com.br.Service;

import com.br.Dto.Request.ComunicadoRequest;
import com.br.Dto.Response.ComunicadoResponse;
import com.br.Dto.Response.UsuarioResumoResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.Comunicado;
import com.br.Entity.ComunicadoStatus;
import com.br.Entity.Funcionario;
import com.br.Enums.Role;
import com.br.Repository.AtletaRepository;
import com.br.Repository.ComunicadoRepository;
import com.br.Repository.ComunicadoStatusRepository;
import com.br.Repository.FuncionarioRepository;
import com.br.Security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Comunicados da equipe. Cada um só é visível para quem enviou e quem recebeu. */
@Service
public class ComunicadoService {

    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ComunicadoRepository comunicadoRepository;
    private final ComunicadoStatusRepository comunicadoStatusRepository;
    private final AtletaRepository atletaRepository;
    private final FuncionarioRepository funcionarioRepository;

    public ComunicadoService(ComunicadoRepository comunicadoRepository,
                             ComunicadoStatusRepository comunicadoStatusRepository,
                             AtletaRepository atletaRepository,
                             FuncionarioRepository funcionarioRepository) {
        this.comunicadoRepository = comunicadoRepository;
        this.comunicadoStatusRepository = comunicadoStatusRepository;
        this.atletaRepository = atletaRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    /** Do mais novo para o mais antigo, sem os que o usuário ocultou. */
    @Transactional(readOnly = true)
    public List<ComunicadoResponse> listar(CustomUserDetails usuario) {
        List<Comunicado> comunicados = usuario.isAtleta()
                ? comunicadoRepository.findVisiveisParaAtleta(usuario.getId())
                : comunicadoRepository.findVisiveisParaFuncionario(usuario.getId());
        return comunicados.stream().map(ComunicadoService::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public ComunicadoResponse buscarPorId(UUID id, CustomUserDetails usuario) {
        return paraResponse(buscarVisivel(id, usuario));
    }

    /** Atletas ativos e funcionários que podem receber um comunicado. */
    @Transactional(readOnly = true)
    public List<UsuarioResumoResponse> listarDestinatariosPossiveis() {
        return Stream.concat(
                atletaRepository.listarResumo().stream()
                        .map(a -> new UsuarioResumoResponse(a.id(), a.nomeCompleto(), "Atleta")),
                funcionarioRepository.findAll().stream()
                        .map(f -> new UsuarioResumoResponse(f.getId(), f.getNome(), f.getRole().name()))
        ).toList();
    }

    @Transactional
    public ComunicadoResponse cadastrar(ComunicadoRequest request, CustomUserDetails usuario) {
        Comunicado comunicado = new Comunicado();
        comunicado.setRemetenteFuncionario(funcionarioRepository.getReferenceById(usuario.getId()));
        comunicado.setData(LocalDate.now());
        preencher(comunicado, request);
        comunicadoRepository.save(comunicado);
        criarStatus(comunicado);
        return paraResponse(comunicado);
    }

    /** Volta a aparecer para quem tinha ocultado, porque o conteúdo mudou. */
    @Transactional
    public ComunicadoResponse atualizar(UUID id, ComunicadoRequest request, CustomUserDetails usuario) {
        Comunicado comunicado = buscarVisivel(id, usuario);
        if (!usuario.isGestao() && !enviadoPor(comunicado, usuario)) {
            throw new AccessDeniedException("O técnico só altera os comunicados que enviou.");
        }
        preencher(comunicado, request);
        comunicadoStatusRepository.deleteByComunicado(comunicado);
        criarStatus(comunicado);
        return paraResponse(comunicado);
    }

    /** Tira o comunicado só da lista de quem pediu. */
    @Transactional
    public void ocultar(UUID id, CustomUserDetails usuario) {
        Optional<ComunicadoStatus> status = usuario.isAtleta()
                ? comunicadoStatusRepository.findByComunicadoIdAndAtletaId(id, usuario.getId())
                : comunicadoStatusRepository.findByComunicadoIdAndFuncionarioId(id, usuario.getId());
        status.orElseThrow(ComunicadoService::naoEncontrado).setOcultado(true);
    }

    /** Apaga para todos os destinatários. */
    @Transactional
    public void deletar(UUID id, CustomUserDetails usuario) {
        Comunicado comunicado = buscarVisivel(id, usuario);
        comunicadoStatusRepository.deleteByComunicado(comunicado);
        comunicadoRepository.delete(comunicado);
    }

    /** Quem não participa recebe "não encontrado", sem saber que o comunicado existe. */
    private Comunicado buscarVisivel(UUID id, CustomUserDetails usuario) {
        return comunicadoRepository.findById(id)
                .filter(comunicado -> enviadoPor(comunicado, usuario) || recebidoPor(comunicado, usuario))
                .orElseThrow(ComunicadoService::naoEncontrado);
    }

    private static boolean enviadoPor(Comunicado comunicado, CustomUserDetails usuario) {
        Funcionario remetente = comunicado.getRemetenteFuncionario();
        return remetente != null && remetente.getId().equals(usuario.getId());
    }

    private static boolean recebidoPor(Comunicado comunicado, CustomUserDetails usuario) {
        Stream<UUID> destinatarios = usuario.isAtleta()
                ? comunicado.getDestinatariosAtletas().stream().map(Atleta::getId)
                : comunicado.getDestinatariosFuncionarios().stream().map(Funcionario::getId);
        return destinatarios.anyMatch(usuario.getId()::equals);
    }

    private void preencher(Comunicado comunicado, ComunicadoRequest request) {
        comunicado.setAssunto(request.assunto());
        comunicado.setMensagem(request.mensagem());
        if (request.data() != null) comunicado.setData(request.data());

        List<UUID> funcionariosIds = Stream.of(request.coordenadorIds(), request.supervisorIds(), request.tecnicoIds())
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .toList();
        comunicado.getDestinatariosFuncionarios().clear();
        comunicado.getDestinatariosFuncionarios().addAll(funcionarioRepository.findAllById(funcionariosIds));
        comunicado.getDestinatariosAtletas().clear();
        if (request.atletasIds() != null) {
            comunicado.getDestinatariosAtletas().addAll(atletaRepository.findAllById(request.atletasIds()));
        }
    }

    private void criarStatus(Comunicado comunicado) {
        List<ComunicadoStatus> status = new ArrayList<>();
        comunicado.getDestinatariosAtletas().forEach(a -> status.add(new ComunicadoStatus(comunicado, a)));
        comunicado.getDestinatariosFuncionarios().forEach(f -> status.add(new ComunicadoStatus(comunicado, f)));
        comunicadoStatusRepository.saveAll(status);
    }

    private static ComunicadoResponse paraResponse(Comunicado comunicado) {
        List<ComunicadoResponse.Participante> destinatarios = Stream.concat(
                comunicado.getDestinatariosAtletas().stream()
                        .map(a -> new ComunicadoResponse.Participante(a.getId(), a.getNome(), Role.ATLETA.name())),
                comunicado.getDestinatariosFuncionarios().stream().map(ComunicadoService::paraParticipante)
        ).toList();
        Funcionario remetente = comunicado.getRemetenteFuncionario();

        return new ComunicadoResponse(
                comunicado.getId(),
                comunicado.getAssunto(),
                comunicado.getMensagem(),
                comunicado.getData() != null ? comunicado.getData().format(FORMATO_BR) : null,
                destinatarios,
                remetente != null ? paraParticipante(remetente) : null
        );
    }

    private static ComunicadoResponse.Participante paraParticipante(Funcionario funcionario) {
        return new ComunicadoResponse.Participante(
                funcionario.getId(), funcionario.getNome(), funcionario.getRole().name());
    }

    private static EntityNotFoundException naoEncontrado() {
        return new EntityNotFoundException("Comunicado não encontrado.");
    }
}
