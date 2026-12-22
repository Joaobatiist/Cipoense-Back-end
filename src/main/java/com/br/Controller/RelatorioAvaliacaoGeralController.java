package com.br.Controller;

import com.br.Dto.Request.RelatorioAvaliacaoGeralRequest;
import com.br.Dto.Response.RelatorioAvaliacaoGeralResponse;
import com.br.Service.RelatorioAvaliacaoGeralService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

/** Avaliações completas dos atletas. */
@RestController
@RequestMapping("/api/relatoriogeral")
public class RelatorioAvaliacaoGeralController {

    private final RelatorioAvaliacaoGeralService relatorioAvaliacaoGeralService;

    public RelatorioAvaliacaoGeralController(RelatorioAvaliacaoGeralService relatorioAvaliacaoGeralService) {
        this.relatorioAvaliacaoGeralService = relatorioAvaliacaoGeralService;
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<RelatorioAvaliacaoGeralResponse> cadastrar(
            @Valid @RequestBody RelatorioAvaliacaoGeralRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(relatorioAvaliacaoGeralService.cadastrar(request));
    }

    @GetMapping("/listar")
    public ResponseEntity<List<RelatorioAvaliacaoGeralResponse>> listar() {
        return ResponseEntity.ok(relatorioAvaliacaoGeralService.listar());
    }

    @GetMapping({"/buscarporid/{id}", "/visualizar/{id}"})
    public ResponseEntity<RelatorioAvaliacaoGeralResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(relatorioAvaliacaoGeralService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RelatorioAvaliacaoGeralResponse> atualizar(
            @PathVariable UUID id, @Valid @RequestBody RelatorioAvaliacaoGeralRequest request) {
        return ResponseEntity.ok(relatorioAvaliacaoGeralService.atualizar(id, request));
    }

    @DeleteMapping("/deletarporid/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        relatorioAvaliacaoGeralService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
