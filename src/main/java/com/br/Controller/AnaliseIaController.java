package com.br.Controller;

import com.br.Dto.Request.AtualizarAnaliseIaRequest;
import com.br.Dto.Response.AnaliseIaResponse;
import com.br.Dto.Response.MinhaAnaliseResponse;
import com.br.Security.CustomUserDetails;
import com.br.Service.AnaliseIaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Análises de desempenho da IA. */
@RestController
@RequestMapping("/api")
public class AnaliseIaController {

    private final AnaliseIaService analiseIaService;

    public AnaliseIaController(AnaliseIaService analiseIaService) {
        this.analiseIaService = analiseIaService;
    }

    @GetMapping("/atleta/minha-analise")
    public ResponseEntity<MinhaAnaliseResponse> buscarMinhaAnalise(@AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(analiseIaService.buscarMinhaAnalise(usuario));
    }

    @GetMapping("/analises/atleta/{email}")
    public ResponseEntity<List<AnaliseIaResponse>> listarPorEmail(@PathVariable String email) {
        return ResponseEntity.ok(analiseIaService.listarPorEmail(email));
    }

    @PutMapping("/analises/Atualizar/{id}")
    public ResponseEntity<AnaliseIaResponse> atualizar(@PathVariable UUID id,
                                                       @Valid @RequestBody AtualizarAnaliseIaRequest request) {
        return ResponseEntity.ok(analiseIaService.atualizar(id, request));
    }

    @DeleteMapping("/analises/delete")
    public ResponseEntity<Void> deletar(@RequestParam UUID id) {
        analiseIaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
