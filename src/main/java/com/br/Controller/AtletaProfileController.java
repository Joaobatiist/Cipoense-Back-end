package com.br.Controller;

import com.br.Dto.Request.AtualizarPerfilRequest;
import com.br.Dto.Response.AtletaProfileResponse;
import com.br.Security.CustomUserDetails;
import com.br.Service.AtletaProfileService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/** Perfil do atleta logado. O id vem sempre do token, nunca da URL. */
@RestController
@RequestMapping("/api/atleta/profile")
public class AtletaProfileController {

    private final AtletaProfileService atletaProfileService;

    public AtletaProfileController(AtletaProfileService atletaProfileService) {
        this.atletaProfileService = atletaProfileService;
    }

    @GetMapping
    public ResponseEntity<AtletaProfileResponse> buscar(@AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(atletaProfileService.buscar(usuario.getId()));
    }

    @PutMapping
    public ResponseEntity<AtletaProfileResponse> atualizar(@AuthenticationPrincipal CustomUserDetails usuario,
                                                               @RequestBody AtualizarPerfilRequest request) {
        return ResponseEntity.ok(atletaProfileService.atualizar(usuario.getId(), request));
    }

    @PostMapping("/photo")
    public ResponseEntity<String> salvarFoto(@AuthenticationPrincipal CustomUserDetails usuario,
                                              @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(atletaProfileService.salvarFoto(usuario.getId(), file));
    }

    @PostMapping("/documents")
    public ResponseEntity<List<AtletaProfileResponse.DocumentoDto>> salvarDocumentos(
            @AuthenticationPrincipal CustomUserDetails usuario,
            @RequestParam("files") MultipartFile[] files) throws IOException {
        return ResponseEntity.ok(atletaProfileService.salvarDocumentos(usuario.getId(), files));
    }

    @DeleteMapping("/documents/{documentoId}")
    public ResponseEntity<Void> removerDocumento(@AuthenticationPrincipal CustomUserDetails usuario,
                                               @PathVariable UUID documentoId) {
        atletaProfileService.removerDocumento(usuario.getId(), documentoId);
        return ResponseEntity.noContent().build();
    }
}
