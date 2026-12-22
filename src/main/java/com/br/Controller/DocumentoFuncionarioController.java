package com.br.Controller;

import com.br.Dto.Response.DocumentoFuncionarioResponse;
import com.br.Entity.DocumentoFuncionario;
import com.br.Service.DocumentoFuncionarioService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/** Documentos internos da equipe. */
@RestController
@RequestMapping("/api")
public class DocumentoFuncionarioController {

    private final DocumentoFuncionarioService documentoFuncionarioService;

    public DocumentoFuncionarioController(DocumentoFuncionarioService documentoFuncionarioService) {
        this.documentoFuncionarioService = documentoFuncionarioService;
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<DocumentoFuncionarioResponse> cadastrar(
            @RequestParam("file") MultipartFile file,
            @RequestParam("descricao") String descricao) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentoFuncionarioService.cadastrar(file, descricao));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<DocumentoFuncionarioResponse>> listar(@RequestParam(required = false) UUID id) {
        return ResponseEntity.ok(documentoFuncionarioService.listar(id));
    }

    @PutMapping("/atualizar")
    public ResponseEntity<DocumentoFuncionarioResponse> atualizar(
            @RequestParam("id") UUID id,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "descricao", required = false) String descricao,
            @RequestParam(value = "nomeArquivo", required = false) String nomeArquivo) throws IOException {
        return ResponseEntity.ok(documentoFuncionarioService.atualizar(id, file, descricao, nomeArquivo));
    }

    @GetMapping("/documento/download/{id}")
    public ResponseEntity<byte[]> baixar(@PathVariable UUID id) {
        DocumentoFuncionario documento = documentoFuncionarioService.buscarPorId(id);
        String nome = documento.getNomeArquivo() != null ? documento.getNomeArquivo() : "documento.pdf";
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nome, StandardCharsets.UTF_8).build().toString())
                .body(documento.getDocumentos());
    }

    @DeleteMapping("/apagar/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        documentoFuncionarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
