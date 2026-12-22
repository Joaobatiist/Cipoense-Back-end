package com.br.Controller;

import com.br.Dto.Request.EscalacaoRequest;
import com.br.Dto.Request.EventoRequest;
import com.br.Dto.Response.AtletaResumoResponse;
import com.br.Dto.Response.EventoResponse;
import com.br.Security.CustomUserDetails;
import com.br.Service.EventoService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Eventos e escalação. */
@RestController
@RequestMapping("/api")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping("/eventos")
    public ResponseEntity<EventoResponse> cadastrar(@Valid @RequestBody EventoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.cadastrar(request));
    }

    @GetMapping("/eventos")
    public ResponseEntity<List<EventoResponse>> listar(@AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(eventoService.listar(usuario));
    }

    @GetMapping("/eventos/{id}")
    public ResponseEntity<EventoResponse> buscarPorId(@PathVariable UUID id,
                                                      @AuthenticationPrincipal CustomUserDetails usuario) {
        return ResponseEntity.ok(eventoService.buscarPorId(id, usuario));
    }

    @PutMapping("/eventos/{id}")
    public ResponseEntity<EventoResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody EventoRequest request) {
        return ResponseEntity.ok(eventoService.atualizar(id, request));
    }

    @DeleteMapping("/eventos/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        eventoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    // Escalação

    @GetMapping("/eventos/{eventoId}/elegiveis")
    public ResponseEntity<List<AtletaResumoResponse>> listarElegiveis(@PathVariable UUID eventoId) {
        return ResponseEntity.ok(eventoService.listarElegiveis(eventoId));
    }

    @PutMapping("/eventos/{eventoId}/escalar/{atletaId}")
    public ResponseEntity<EventoResponse> escalar(@PathVariable UUID eventoId, @PathVariable UUID atletaId) {
        return ResponseEntity.ok(eventoService.escalar(eventoId, atletaId));
    }

    @DeleteMapping("/eventos/{eventoId}/escalar/{atletaId}")
    public ResponseEntity<EventoResponse> removerEscalado(@PathVariable UUID eventoId, @PathVariable UUID atletaId) {
        return ResponseEntity.ok(eventoService.removerEscalado(eventoId, atletaId));
    }

    @PutMapping("/presenca/evento/{eventoId}/escalar")
    public ResponseEntity<String> definirEscalacao(@PathVariable UUID eventoId,
                                                   @Valid @RequestBody EscalacaoRequest request) {
        eventoService.definirEscalacao(eventoId, request);
        return ResponseEntity.ok("Atletas escalados para o evento com sucesso!");
    }
}
