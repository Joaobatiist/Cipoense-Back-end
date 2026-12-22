package com.br.Controller;

import com.br.Dto.Request.AtualizarAtletaRequest;
import com.br.Dto.Request.CadastrarAtletaRequest;
import com.br.Dto.Response.AtletaProfileResponse;
import com.br.Dto.Response.AtletaResumoResponse;
import com.br.Dto.Response.MedidaFisicaResponse;
import com.br.Security.CustomUserDetails;
import com.br.Service.AtletaService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/** Atletas, na visão da equipe. O próprio atleta usa AtletaProfileController. */
@RestController
@RequestMapping("/api")
public class AtletaController {

    private final AtletaService atletaService;

    public AtletaController(AtletaService atletaService) {
        this.atletaService = atletaService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<AtletaProfileResponse> cadastrar(@Valid @RequestBody CadastrarAtletaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atletaService.cadastrar(request));
    }

    // Listas leves para seletores e filtros

    @GetMapping("/atletas/listagem")
    public ResponseEntity<List<AtletaResumoResponse>> listarResumo() {
        return ResponseEntity.ok(atletaService.listarResumo());
    }

    @GetMapping("/atletas/subdivisoes")
    public ResponseEntity<List<String>> listarSubDivisoes() {
        return ResponseEntity.ok(atletaService.listarSubDivisoes());
    }

    @GetMapping("/atletas/posicoes")
    public ResponseEntity<List<String>> listarPosicoes() {
        return ResponseEntity.ok(atletaService.listarPosicoes());
    }

    // Ficha

    @GetMapping("/supervisor/atletas")
    public ResponseEntity<List<AtletaProfileResponse>> listar(@AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(atletaService.listar(usuario));
    }

    @GetMapping("/supervisor/atletas/{atletaId}")
    public ResponseEntity<AtletaProfileResponse> buscarPorId(@PathVariable UUID atletaId,
                                                             @AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(atletaService.buscarPorId(atletaId, usuario));
    }

    @GetMapping("/supervisor/atletas/{atletaId}/medidas")
    public ResponseEntity<List<MedidaFisicaResponse>> listarMedidas(@PathVariable UUID atletaId) {
        return ResponseEntity.ok(atletaService.listarMedidas(atletaId));
    }

    @PutMapping("/supervisor/atletas/{atletaId}")
    public ResponseEntity<AtletaProfileResponse> atualizar(@PathVariable UUID atletaId,
                                                           @RequestBody AtualizarAtletaRequest request) {
        return ResponseEntity.ok(atletaService.atualizar(atletaId, request));
    }

    @DeleteMapping("/supervisor/atletas/deletar/{atletaId}")
    public ResponseEntity<Void> inativar(@PathVariable UUID atletaId) {
        atletaService.inativar(atletaId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/supervisor/atletas/{atletaId}/documento-pdf")
    public ResponseEntity<AtletaProfileResponse.DocumentoDto> salvarPdfPrincipal(
            @PathVariable UUID atletaId, @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(atletaService.salvarPdfPrincipal(atletaId, file));
    }

    @DeleteMapping("/supervisor/atletas/{atletaId}/documento-pdf")
    public ResponseEntity<Void> removerPdfPrincipal(@PathVariable UUID atletaId) {
        atletaService.removerPdfPrincipal(atletaId);
        return ResponseEntity.noContent().build();
    }
}
