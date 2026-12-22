package com.br.Controller;

import com.br.Dto.Request.AtualizarFuncionarioRequest;
import com.br.Dto.Request.CadastrarFuncionarioRequest;
import com.br.Dto.Response.FuncionarioResponse;
import com.br.Security.CustomUserDetails;
import com.br.Service.FuncionarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @PostMapping("/cadastro/funcionarios")
    public ResponseEntity<FuncionarioResponse> cadastrar(@Valid @RequestBody CadastrarFuncionarioRequest request,
                                                         @AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(funcionarioService.cadastrar(request, usuario));
    }

    @GetMapping("/api/funcionarios/listarfuncionarios")
    public ResponseEntity<List<FuncionarioResponse>> listar(@AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(funcionarioService.listar(usuario));
    }

    @PutMapping("/api/funcionarios/{id}")
    public ResponseEntity<String> atualizar(@PathVariable UUID id,
                                            @Valid @RequestBody AtualizarFuncionarioRequest request,
                                            @AuthenticationPrincipal CustomUserDetails usuario) {
        funcionarioService.atualizar(id, request, usuario);
        return ResponseEntity.ok("Funcionário atualizado com sucesso!");
    }

    @DeleteMapping("/api/funcionarios/{id}")
    public ResponseEntity<String> deletar(@PathVariable UUID id, @AuthenticationPrincipal CustomUserDetails usuario) {
        funcionarioService.deletar(id, usuario);
        return ResponseEntity.ok("Funcionário excluído com sucesso!");
    }
}
