package com.br.Service;

import com.br.Entity.Atleta.Atleta;
import com.br.Entity.Atleta.DocumentoAtleta;
import com.br.Repository.DocumentoAtletaRepository;
import com.br.Security.CustomUserDetails;
import com.br.Enums.CategoriaDocumento;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

/** Foto, PDF principal e outros documentos: o arquivo fica no disco e o banco guarda só o caminho. */
@Service
public class DocumentoAtletaService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentoAtletaService.class);
    private static final String PREFIXO_URL = "/uploads/";

    private final DocumentoAtletaRepository documentoAtletaRepository;
    private final String uploadDir;

    public DocumentoAtletaService(DocumentoAtletaRepository documentoAtletaRepository,
                                  @Value("${file.upload-dir}") String uploadDir) {
        this.documentoAtletaRepository = documentoAtletaRepository;
        this.uploadDir = uploadDir;
    }

    @Transactional
    public DocumentoAtleta salvar(Atleta atleta, MultipartFile file, CategoriaDocumento categoria) throws IOException {
        return salvar(atleta, file.getBytes(), file.getOriginalFilename(), file.getContentType(), categoria);
    }

    @Transactional
    public DocumentoAtleta salvar(Atleta atleta, byte[] conteudo, String nomeOriginal, String contentType,
                                  CategoriaDocumento categoria) throws IOException {
        int ponto = nomeOriginal != null ? nomeOriginal.lastIndexOf('.') : -1;
        // Só letras e números, para o nome enviado não interferir no caminho do arquivo
        String extensao = ponto > 0 ? nomeOriginal.substring(ponto + 1).replaceAll("[^A-Za-z0-9]", "") : "";

        DocumentoAtleta documento = new DocumentoAtleta();
        documento.setNome(nomeOriginal);
        documento.setUrl(PREFIXO_URL + "doc_" + atleta.getId() + "_" + UUID.randomUUID()
                + (extensao.isEmpty() ? "" : "." + extensao));
        documento.setTipo(extensao.toUpperCase());
        documento.setContentType(contentType);
        documento.setCategoria(categoria);
        documento.setAtleta(atleta);

        Path destino = caminho(documento);
        Files.createDirectories(destino.getParent());
        Files.write(destino, conteudo);

        DocumentoAtleta salvo = documentoAtletaRepository.save(documento);
        atleta.getDocumentos().add(salvo);
        return salvo;
    }

    /** Para foto e PDF principal, que são únicos: troca o anterior pelo novo. */
    @Transactional
    public DocumentoAtleta substituir(Atleta atleta, MultipartFile file, CategoriaDocumento categoria) throws IOException {
        atleta.buscarDocumento(categoria).ifPresent(this::remover);
        return salvar(atleta, file, categoria);
    }

    @Transactional
    public void remover(DocumentoAtleta documento) {
        documento.getAtleta().getDocumentos().remove(documento); // orphanRemoval apaga a linha
        Path arquivo = caminho(documento);
        // Só apaga do disco se o banco confirmar
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    Files.deleteIfExists(arquivo);
                } catch (IOException e) {
                    logger.warn("Não foi possível apagar o arquivo {}", arquivo, e);
                }
            }
        });
    }

    /**
     * Supervisor e coordenador abrem tudo, o atleta abre só o que é dele e o técnico só fotos.
     * Sem permissão, responde como se o arquivo não existisse.
     */
    @Transactional(readOnly = true)
    public Resource abrir(String nomeArquivo, CustomUserDetails usuario) {
        return documentoAtletaRepository.findByUrl(PREFIXO_URL + nomeArquivo)
                .filter(doc -> switch (usuario.getRole()) {
                    case SUPERVISOR, COORDENADOR -> true;
                    case TECNICO -> doc.getCategoria() == CategoriaDocumento.FOTO;
                    case ATLETA -> doc.getAtleta().getId().equals(usuario.getId());
                })
                .map(doc -> new FileSystemResource(caminho(doc)))
                .filter(Resource::exists)
                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado."));
    }

    /** Para a tela exibir a foto direto. Null se não houver foto. */
    public String fotoComoDataUri(Atleta atleta) {
        return atleta.buscarDocumento(CategoriaDocumento.FOTO).map(foto -> {
            try {
                return "data:" + foto.getContentType() + ";base64,"
                        + Base64.getEncoder().encodeToString(Files.readAllBytes(caminho(foto)));
            } catch (IOException e) {
                logger.warn("Foto do atleta {} não encontrada no disco", atleta.getId());
                return null;
            }
        }).orElse(null);
    }

    private Path caminho(DocumentoAtleta documento) {
        return Paths.get(uploadDir, documento.getUrl().substring(PREFIXO_URL.length()));
    }
}
