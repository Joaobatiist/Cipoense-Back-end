package com.br.Controller;

import com.br.Service.DocumentoAtletaService;
import com.br.Security.CustomUserDetails;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Entrega os arquivos de /uploads conferindo de quem é o documento. */
@RestController
public class DocumentoAtletaController {

    private final DocumentoAtletaService documentoAtletaService;

    public DocumentoAtletaController(DocumentoAtletaService documentoAtletaService) {
        this.documentoAtletaService = documentoAtletaService;
    }

    @GetMapping("/uploads/{nomeArquivo}")
    public ResponseEntity<Resource> abrir(@PathVariable String nomeArquivo,
                                          @AuthenticationPrincipal CustomUserDetails usuario) {
        Resource arquivo = documentoAtletaService.abrir(nomeArquivo, usuario);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(arquivo);
    }
}
