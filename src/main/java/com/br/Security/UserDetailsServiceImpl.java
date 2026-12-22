package com.br.Security;

import com.br.Entity.Atleta.Atleta;
import com.br.Repository.AtletaRepository;
import com.br.Entity.Funcionario;
import com.br.Entity.Usuario;
import com.br.Enums.Role;
import com.br.Enums.StatusAtleta;
import com.br.Repository.FuncionarioRepository;
import com.br.Repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Busca quem está fazendo login. */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final AtletaRepository atletaRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository,
                                  FuncionarioRepository funcionarioRepository,
                                  AtletaRepository atletaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.atletaRepository = atletaRepository;
    }

    /** O id do login (e do token) é o do Atleta ou do Funcionario, não o de Usuario. */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));

        // Atleta inativo não entra, nem com token antigo
        Optional<UUID> perfilId = usuario.getRole() == Role.ATLETA
                ? atletaRepository.findByUsuarioId(usuario.getId())
                        .filter(atleta -> atleta.getStatus() == StatusAtleta.ATIVO)
                        .map(Atleta::getId)
                : funcionarioRepository.findByUsuarioId(usuario.getId()).map(Funcionario::getId);

        return new CustomUserDetails(
                perfilId.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado.")),
                usuario.getEmail(),
                usuario.getSenha(),
                usuario.getNome(),
                usuario.getRole()
        );
    }
}
