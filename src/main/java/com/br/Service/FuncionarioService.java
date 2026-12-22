package com.br.Service;

import com.br.Config.TextoUtil;
import com.br.Dto.Request.AtualizarFuncionarioRequest;
import com.br.Dto.Request.CadastrarFuncionarioRequest;
import com.br.Dto.Response.FuncionarioResponse;
import com.br.Entity.Funcionario;
import com.br.Entity.Usuario;
import com.br.Enums.Role;
import com.br.Repository.FuncionarioRepository;
import com.br.Repository.UsuarioRepository;
import com.br.Security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Cadastro e gestão da equipe. */
@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public FuncionarioService(FuncionarioRepository funcionarioRepository,
                              UsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder) {
        this.funcionarioRepository = funcionarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** O técnico recebe só o contato dos colegas, sem CPF e data de nascimento. */
    @Transactional(readOnly = true)
    public List<FuncionarioResponse> listar(CustomUserDetails usuario) {
        return funcionarioRepository.findAll().stream()
                .map(usuario.isGestao() ? FuncionarioResponse::completo : FuncionarioResponse::contato)
                .toList();
    }

    @Transactional
    public FuncionarioResponse cadastrar(CadastrarFuncionarioRequest request, CustomUserDetails usuario) {
        validarCargo(request.role(), usuario);
        String cpf = TextoUtil.normalizarCpf(request.cpf());
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Já existe um usuário com este email.");
        }
        if (cpf != null && funcionarioRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("Já existe um funcionário com este CPF.");
        }

        Funcionario funcionario = new Funcionario();
        funcionario.setUsuario(Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .role(request.role())
                .build());
        funcionario.setDataNascimento(request.dataNascimento());
        funcionario.setCpf(cpf);
        funcionario.setTelefone(TextoUtil.somenteDigitos(request.telefone()));
        return FuncionarioResponse.completo(funcionarioRepository.save(funcionario));
    }

    @Transactional
    public void atualizar(UUID id, AtualizarFuncionarioRequest request, CustomUserDetails usuario) {
        Funcionario funcionario = buscarEntidade(id);
        validarCargo(funcionario.getRole(), usuario);
        validarCargo(request.role(), usuario);

        Usuario login = funcionario.getUsuario();
        String cpf = TextoUtil.normalizarCpf(request.cpf());
        if (usuarioRepository.existsByEmailAndIdNot(request.email(), login.getId())) {
            throw new IllegalArgumentException("Já existe um usuário com este email.");
        }
        if (cpf != null && funcionarioRepository.existsByCpfAndIdNot(cpf, id)) {
            throw new IllegalArgumentException("Já existe um funcionário com este CPF.");
        }

        login.setNome(request.nome());
        login.setEmail(request.email());
        login.setRole(request.role());
        funcionario.setDataNascimento(request.dataNascimento());
        funcionario.setCpf(cpf);
        funcionario.setTelefone(TextoUtil.somenteDigitos(request.telefone()));
    }

    @Transactional
    public void deletar(UUID id, CustomUserDetails usuario) {
        Funcionario funcionario = buscarEntidade(id);
        validarCargo(funcionario.getRole(), usuario);
        funcionarioRepository.delete(funcionario);
    }

    /** Só um supervisor cria, altera ou exclui outro supervisor: impede alguém de aumentar o próprio acesso. */
    private static void validarCargo(Role cargo, CustomUserDetails usuario) {
        if (cargo == Role.ATLETA) {
            throw new IllegalArgumentException("Informe um cargo de funcionário: SUPERVISOR, COORDENADOR ou TECNICO.");
        }
        if (cargo == Role.SUPERVISOR && usuario.getRole() != Role.SUPERVISOR) {
            throw new AccessDeniedException("Só um supervisor gerencia supervisores.");
        }
    }

    private Funcionario buscarEntidade(UUID id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Funcionário não encontrado."));
    }
}
