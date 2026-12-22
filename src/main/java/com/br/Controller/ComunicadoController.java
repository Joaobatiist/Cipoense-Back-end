package com.br.Controller;

import com.br.Dto.Request.ComunicadoRequest;
import com.br.Dto.Response.ComunicadoResponse;
import com.br.Dto.Response.UsuarioResumoResponse;
import com.br.Security.CustomUserDetails;
import com.br.Service.ComunicadoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ComunicadoController {

    private final ComunicadoService comunicadoService;

    public ComunicadoController(ComunicadoService comunicadoService) {
        this.comunicadoService = comunicadoService;
    }

    @GetMapping("/usuarios-para-comunicado")
    public ResponseEntity<List<UsuarioResumoResponse>> listarDestinatariosPossiveis() {
        return ResponseEntity.ok(comunicadoService.listarDestinatariosPossiveis());
    }

    @PostMapping("/comunicados")
    public ResponseEntity<ComunicadoResponse> cadastrar(@RequestBody ComunicadoRequest request,
                                                        @AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comunicadoService.cadastrar(request, usuario));
    }

    @GetMapping("/comunicados")
    public ResponseEntity<List<ComunicadoResponse>> listar(@AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(comunicadoService.listar(usuario));
    }

    @GetMapping("/comunicados/{id}")
    public ResponseEntity<ComunicadoResponse> buscarPorId(@PathVariable UUID id,
                                                          @AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(comunicadoService.buscarPorId(id, usuario));
    }

    @PutMapping("/comunicados/{id}")
    public ResponseEntity<ComunicadoResponse> atualizar(@PathVariable UUID id, @RequestBody ComunicadoRequest request,
                                                        @AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(comunicadoService.atualizar(id, request, usuario));
    }

    @PutMapping("/comunicados/ocultar/{id}")
    public ResponseEntity<Void> ocultar(@PathVariable UUID id, @AuthenticationPrincipal CustomUserDetails usuario) {
        comunicadoService.ocultar(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/comunicados/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id, @AuthenticationPrincipal CustomUserDetails usuario) {
        comunicadoService.deletar(id, usuario);
        return ResponseEntity.noContent().build();
    }
}
