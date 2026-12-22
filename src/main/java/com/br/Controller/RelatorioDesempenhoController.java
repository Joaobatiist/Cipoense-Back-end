package com.br.Controller;

import com.br.Dto.Request.RelatorioDesempenhoRequest;
import com.br.Dto.Response.NotasAtletaResponse;
import com.br.Dto.Response.RelatorioDesempenhoResponse;
import com.br.Service.RelatorioDesempenhoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Notas de desempenho de todas as avaliações. */
@RestController
@RequestMapping("/api/relatorios/desempenho")
public class RelatorioDesempenhoController {

    private final RelatorioDesempenhoService relatorioDesempenhoService;

    public RelatorioDesempenhoController(RelatorioDesempenhoService relatorioDesempenhoService) {
        this.relatorioDesempenhoService = relatorioDesempenhoService;
    }

    @GetMapping("/visualizar")
    public ResponseEntity<List<NotasAtletaResponse<RelatorioDesempenhoResponse>>> listar() {
        return ResponseEntity.ok(relatorioDesempenhoService.listar());
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<RelatorioDesempenhoResponse> atualizar(@PathVariable UUID id,
            @Valid @RequestBody RelatorioDesempenhoRequest request) {
        return ResponseEntity.ok(relatorioDesempenhoService.atualizar(id, request));
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        relatorioDesempenhoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
