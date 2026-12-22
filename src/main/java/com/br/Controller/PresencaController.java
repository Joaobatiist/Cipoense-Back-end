package com.br.Controller;

import com.br.Dto.Request.PresencaRequest;
import com.br.Dto.Response.HistoricoPresencaResponse;
import com.br.Dto.Response.PresencaResponse;
import com.br.Service.PresencaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/presenca")
public class PresencaController {

    private final PresencaService presencaService;

    public PresencaController(PresencaService presencaService) {
        this.presencaService = presencaService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<String> registrar(@RequestBody List<PresencaRequest> request) {
        presencaService.registrar(request);
        return ResponseEntity.ok("Presenças registradas com sucesso!");
    }

    @GetMapping("/evento/{eventoId}")
    public ResponseEntity<List<PresencaResponse>> listarPorEvento(@PathVariable UUID eventoId) {
        return ResponseEntity.ok(presencaService.listarPorEvento(eventoId));
    }

    @GetMapping("/historico")
    public ResponseEntity<List<HistoricoPresencaResponse>> listarHistorico() {
        return ResponseEntity.ok(presencaService.listarHistorico());
    }
}
