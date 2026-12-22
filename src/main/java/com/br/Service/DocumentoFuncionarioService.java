package com.br.Service;

import com.br.Dto.Response.DocumentoFuncionarioResponse;
import com.br.Entity.DocumentoFuncionario;
import com.br.Repository.DocumentoFuncionarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Documentos internos em PDF, guardados no banco. */
@Service
public class DocumentoFuncionarioService {

    private final DocumentoFuncionarioRepository documentoFuncionarioRepository;

    public DocumentoFuncionarioService(DocumentoFuncionarioRepository documentoFuncionarioRepository) {
        this.documentoFuncionarioRepository = documentoFuncionarioRepository;
    }

    /** @param id opcional: traz só esse documento */
    @Transactional(readOnly = true)
    public List<DocumentoFuncionarioResponse> listar(UUID id) {
        if (id != null) {
            return List.of(paraResponse(buscarPorId(id)));
        }
        return documentoFuncionarioRepository.listarSemConteudo();
    }

    @Transactional(readOnly = true)
    public DocumentoFuncionario buscarPorId(UUID id) {
        return documentoFuncionarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado."));
    }

    @Transactional
    public DocumentoFuncionarioResponse cadastrar(MultipartFile file, String descricao) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("O arquivo é obrigatório.");
        }
        DocumentoFuncionario documento = new DocumentoFuncionario();
        documento.setDescricao(descricao);
        definirArquivo(documento, file);
        return paraResponse(documentoFuncionarioRepository.save(documento));
    }

    /** Só altera o que for enviado. */
    @Transactional
    public DocumentoFuncionarioResponse atualizar(UUID id, MultipartFile file, String descricao, String nomeArquivo)
            throws IOException {
        DocumentoFuncionario documento = buscarPorId(id);
        if (descricao != null) documento.setDescricao(descricao);
        if (file != null && !file.isEmpty()) definirArquivo(documento, file);
        if (nomeArquivo != null) documento.setNomeArquivo(nomeArquivo);
        return paraResponse(documento);
    }

    @Transactional
    public void deletar(UUID id) {
        documentoFuncionarioRepository.delete(buscarPorId(id));
    }

    private static void definirArquivo(DocumentoFuncionario documento, MultipartFile file) throws IOException {
        documento.setDocumentos(file.getBytes());
        documento.setNomeArquivo(file.getOriginalFilename());
        documento.setDataUpload(LocalDateTime.now());
    }

    private static DocumentoFuncionarioResponse paraResponse(DocumentoFuncionario documento) {
        return new DocumentoFuncionarioResponse(documento.getId(), documento.getDescricao(),
                documento.getNomeArquivo(), documento.getDataUpload());
    }
}
