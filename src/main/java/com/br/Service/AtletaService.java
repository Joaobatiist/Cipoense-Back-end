package com.br.Service;

import com.br.Config.TextoUtil;
import com.br.Dto.Request.AtualizarAtletaRequest;
import com.br.Dto.Request.CadastrarAtletaRequest;
import com.br.Dto.Response.AtletaProfileResponse;
import com.br.Dto.Response.AtletaResumoResponse;
import com.br.Dto.Response.MedidaFisicaResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.Atleta.DadosEscolares;
import com.br.Entity.Atleta.FichaSaude;
import com.br.Entity.Atleta.MedidaFisica;
import com.br.Entity.Atleta.Responsavel;
import com.br.Entity.Usuario;
import com.br.Enums.CategoriaDocumento;
import com.br.Enums.Role;
import com.br.Enums.StatusAtleta;
import com.br.Repository.AtletaRepository;
import com.br.Repository.MedidaFisicaRepository;
import com.br.Repository.ResponsavelRepository;
import com.br.Repository.UsuarioRepository;
import com.br.Security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

/** Gestão de atletas pela equipe (supervisor, coordenador e técnico). */
@Service
public class AtletaService {

    private final AtletaRepository atletaRepository;
    private final MedidaFisicaRepository medidaFisicaRepository;
    private final ResponsavelRepository responsavelRepository;
    private final UsuarioRepository usuarioRepository;
    private final DocumentoAtletaService documentoAtletaService;
    private final PasswordEncoder passwordEncoder;

    public AtletaService(AtletaRepository atletaRepository,
                         MedidaFisicaRepository medidaFisicaRepository,
                         ResponsavelRepository responsavelRepository,
                         UsuarioRepository usuarioRepository,
                         DocumentoAtletaService documentoAtletaService,
                         PasswordEncoder passwordEncoder) {
        this.atletaRepository = atletaRepository;
        this.medidaFisicaRepository = medidaFisicaRepository;
        this.responsavelRepository = responsavelRepository;
        this.usuarioRepository = usuarioRepository;
        this.documentoAtletaService = documentoAtletaService;
        this.passwordEncoder = passwordEncoder;
    }

    /** Cadastra o atleta já com o login dele. */
    @Transactional
    public AtletaProfileResponse cadastrar(CadastrarAtletaRequest request) {
        String cpf = TextoUtil.normalizarCpf(request.cpf());
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Já existe um usuário com este email.");
        }
        if (cpf != null && atletaRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("Já existe um atleta com este CPF.");
        }

        Atleta atleta = new Atleta();
        atleta.setUsuario(Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .role(Role.ATLETA)
                .build());
        atleta.setDataNascimento(request.dataNascimento());
        atleta.setCpf(cpf);
        atleta.setEndereco(request.endereco());
        atleta.setSubDivisao(request.subDivisao());
        atleta.setPosicao(request.posicao());
        atleta.setIsencao(Boolean.TRUE.equals(request.isencao()));
        if (request.massa() != null || request.altura() != null) {
            atleta.getMedidas().add(new MedidaFisica(atleta, request.massa(), request.altura()));
        }

        FichaSaude saude = atleta.getFichaSaude();
        saude.setTipoSanguineo(request.tipoSanguineo());
        saude.setAlergias(request.alergias());
        saude.setProblemaDeSaude(request.problemaDeSaude());

        DadosEscolares escola = atleta.getDadosEscolares();
        escola.setEscola(request.escola());
        escola.setContatoEscola(request.contatoEscola());
        escola.setAnoEscolar(request.anoEscolar());
        escola.setHorarioDeAula(request.horarioDeAula());

        atleta.setResponsavel(buscarOuCriarResponsavel(request.responsavel()));

        return AtletaMapper.paraGestao(atletaRepository.save(atleta));
    }

    /** O técnico recebe a ficha sem documentos nem dados pessoais. */
    @Transactional(readOnly = true)
    public List<AtletaProfileResponse> listar(CustomUserDetails usuario) {
        return atletaRepository.findAllByStatus(StatusAtleta.ATIVO).stream()
                .map(atleta -> AtletaMapper.para(usuario, atleta))
                .toList();
    }

    @Transactional(readOnly = true)
    public AtletaProfileResponse buscarPorId(UUID atletaId, CustomUserDetails usuario) {
        Atleta atleta = buscarEntidade(atletaId);
        return AtletaMapper.para(usuario, atleta).toBuilder()
                .foto(documentoAtletaService.fotoComoDataUri(atleta))
                .build();
    }

    @Transactional(readOnly = true)
    public List<AtletaResumoResponse> listarResumo() {
        return atletaRepository.listarResumo();
    }

    @Transactional(readOnly = true)
    public List<String> listarSubDivisoes() {
        return atletaRepository.listarSubDivisoes().stream().sorted().map(Enum::name).toList();
    }

    @Transactional(readOnly = true)
    public List<String> listarPosicoes() {
        return atletaRepository.listarPosicoes().stream().sorted().map(Enum::name).toList();
    }

    @Transactional(readOnly = true)
    public List<MedidaFisicaResponse> listarMedidas(UUID atletaId) {
        return medidaFisicaRepository.findByAtletaIdOrderByDataMedicaoAsc(atletaId).stream()
                .map(MedidaFisicaResponse::de)
                .toList();
    }

    /** Atualização parcial: campo null fica como está. */
    @Transactional
    public AtletaProfileResponse atualizar(UUID atletaId, AtualizarAtletaRequest request) {
        Atleta atleta = buscarEntidade(atletaId);

        alterarLogin(atleta, request.nome(), request.email());
        if (request.cpf() != null) {
            String cpf = TextoUtil.normalizarCpf(request.cpf());
            if (cpf != null && atletaRepository.existsByCpfAndIdNot(cpf, atletaId)) {
                throw new IllegalArgumentException("Já existe um atleta com este CPF.");
            }
            atleta.setCpf(cpf);
        }
        if (AtletaMapper.temTexto(request.dataNascimento())) {
            atleta.setDataNascimento(AtletaMapper.lerData(request.dataNascimento()));
        }

        seInformado(request.endereco(), atleta::setEndereco);
        seInformado(request.subDivisao(), atleta::setSubDivisao);
        seInformado(request.posicao(), atleta::setPosicao);
        seInformado(request.isAptoParaJogar(), atleta::setIsAptoParaJogar);
        seInformado(request.isencao(), atleta::setIsencao);

        FichaSaude saude = atleta.getFichaSaude();
        seInformado(request.tipoSanguineo(), saude::setTipoSanguineo);
        seInformado(request.alergias(), saude::setAlergias);
        seInformado(request.problemaDeSaude(), saude::setProblemaDeSaude);

        DadosEscolares escola = atleta.getDadosEscolares();
        seInformado(request.escola(), escola::setEscola);
        seInformado(request.contatoEscola(), escola::setContatoEscola);
        seInformado(request.anoEscolar(), escola::setAnoEscolar);
        seInformado(request.horarioDeAula(), escola::setHorarioDeAula);

        atualizarResponsavel(atleta, request);
        atualizarMedidas(atleta, request);

        return AtletaMapper.paraGestao(atletaRepository.save(atleta));
    }

    /** Não apaga: inativa. Mantém presenças, relatórios e comunicados, e bloqueia o login. */
    @Transactional
    public void inativar(UUID atletaId) {
        buscarEntidade(atletaId).setStatus(StatusAtleta.INATIVO);
    }

    @Transactional
    public AtletaProfileResponse.DocumentoDto salvarPdfPrincipal(UUID atletaId, MultipartFile file) throws IOException {
        return AtletaMapper.paraDto(documentoAtletaService.substituir(
                buscarEntidade(atletaId), file, CategoriaDocumento.PDF_PRINCIPAL));
    }

    @Transactional
    public void removerPdfPrincipal(UUID atletaId) {
        Atleta atleta = buscarEntidade(atletaId);
        atleta.buscarDocumento(CategoriaDocumento.PDF_PRINCIPAL).ifPresent(documentoAtletaService::remover);
    }

    private void atualizarResponsavel(Atleta atleta, AtualizarAtletaRequest request) {
        if (atleta.getResponsavel() == null) {
            boolean temDados = AtletaMapper.temTexto(request.nomeResponsavel())
                    || AtletaMapper.temTexto(request.contatoResponsavel())
                    || AtletaMapper.temTexto(request.contatoExtra());
            if (!temDados) return;
            atleta.setResponsavel(new Responsavel());
        }
        Responsavel responsavel = atleta.getResponsavel();
        seInformado(request.nomeResponsavel(), responsavel::setNome);
        seInformado(request.contatoResponsavel(), responsavel::setTelefone);
        seInformado(request.contatoExtra(), responsavel::setContatoExtra);
    }

    /** Mudou peso ou altura: cria uma medida nova, ou corrige a de hoje se já existir. */
    private void atualizarMedidas(Atleta atleta, AtualizarAtletaRequest request) {
        MedidaFisica atual = atleta.getMedidaAtual();
        Double massaAtual = atual != null ? atual.getMassa() : null;
        Double alturaAtual = atual != null ? atual.getAltura() : null;
        Double massa = request.massa() != null ? request.massa() : massaAtual;
        Double altura = request.altura() != null ? request.altura() : alturaAtual;
        if (Objects.equals(massa, massaAtual) && Objects.equals(altura, alturaAtual)) return;

        if (atual != null && atual.getDataMedicao().equals(LocalDate.now())) {
            atual.setMassa(massa);
            atual.setAltura(altura);
        } else {
            atleta.getMedidas().add(new MedidaFisica(atleta, massa, altura));
        }
    }

    private static <T> void seInformado(T valor, Consumer<T> setter) {
        if (valor != null) setter.accept(valor);
    }

    /** Troca nome e email de login. Vazio não altera. */
    void alterarLogin(Atleta atleta, String nome, String email) {
        Usuario login = atleta.getUsuario();
        if (AtletaMapper.temTexto(nome)) {
            login.setNome(nome);
        }
        if (AtletaMapper.temTexto(email)) {
            if (usuarioRepository.existsByEmailAndIdNot(email, login.getId())) {
                throw new IllegalArgumentException("Já existe um usuário com este email.");
            }
            login.setEmail(email);
        }
    }

    Atleta buscarEntidade(UUID atletaId) {
        return atletaRepository.findById(atletaId)
                .orElseThrow(() -> new EntityNotFoundException("Atleta não encontrado."));
    }

    /**
     * Irmãos compartilham o responsável, identificado pelo CPF.
     * Se já existe, só completa o que estava vazio, para um CPF digitado errado
     * não sobrescrever os dados de outra família.
     */
    private Responsavel buscarOuCriarResponsavel(CadastrarAtletaRequest.ResponsavelRequest dados) {
        String cpf = TextoUtil.normalizarCpf(dados.cpf());
        Responsavel responsavel = cpf == null
                ? new Responsavel()
                : responsavelRepository.findByCpf(cpf).orElseGet(Responsavel::new);

        responsavel.setCpf(cpf);
        responsavel.setNome(manterOuPreencher(responsavel.getNome(), dados.nome()));
        responsavel.setTelefone(manterOuPreencher(responsavel.getTelefone(), dados.telefone()));
        responsavel.setContatoExtra(manterOuPreencher(responsavel.getContatoExtra(), dados.contatoExtra()));
        responsavel.setEmail(manterOuPreencher(responsavel.getEmail(), dados.email()));
        return responsavelRepository.save(responsavel);
    }

    private static String manterOuPreencher(String atual, String novo) {
        return AtletaMapper.temTexto(atual) ? atual : novo;
    }
}
