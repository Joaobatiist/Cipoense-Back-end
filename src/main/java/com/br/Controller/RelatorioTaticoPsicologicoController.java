package com.br.Controller;

import com.br.Dto.Request.RelatorioTaticoPsicologicoRequest;
import com.br.Dto.Response.NotasAtletaResponse;
import com.br.Dto.Response.RelatorioTaticoPsicologicoResponse;
import com.br.Service.RelatorioTaticoPsicologicoService;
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

/** Notas táticas e psicológicas de todas as avaliações. */
@RestController
@RequestMapping("/api/relatorios/tatico")
public class RelatorioTaticoPsicologicoController {

    private final RelatorioTaticoPsicologicoService relatorioTaticoPsicologicoService;

    public RelatorioTaticoPsicologicoController(RelatorioTaticoPsicologicoService relatorioTaticoPsicologicoService) {
        this.relatorioTaticoPsicologicoService = relatorioTaticoPsicologicoService;
    }

    @GetMapping("/visualizar")
    public ResponseEntity<List<NotasAtletaResponse<RelatorioTaticoPsicologicoResponse>>> listar() {
        return ResponseEntity.ok(relatorioTaticoPsicologicoService.listar());
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<RelatorioTaticoPsicologicoResponse> atualizar(@PathVariable UUID id,
            @Valid @RequestBody RelatorioTaticoPsicologicoRequest request) {
        return ResponseEntity.ok(relatorioTaticoPsicologicoService.atualizar(id, request));
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        relatorioTaticoPsicologicoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
