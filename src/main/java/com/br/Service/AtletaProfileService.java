package com.br.Service;

import com.br.Dto.Request.AtualizarPerfilRequest;
import com.br.Dto.Response.AtletaProfileResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.Atleta.DocumentoAtleta;
import com.br.Entity.Atleta.Responsavel;
import com.br.Enums.CategoriaDocumento;
import com.br.Repository.DocumentoAtletaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** O que o próprio atleta faz no perfil dele. */
@Service
public class AtletaProfileService {

    private final AtletaService atletaService;
    private final DocumentoAtletaRepository documentoAtletaRepository;
    private final DocumentoAtletaService documentoAtletaService;

    public AtletaProfileService(AtletaService atletaService,
                                DocumentoAtletaRepository documentoAtletaRepository,
                                DocumentoAtletaService documentoAtletaService) {
        this.atletaService = atletaService;
        this.documentoAtletaRepository = documentoAtletaRepository;
        this.documentoAtletaService = documentoAtletaService;
    }

    @Transactional(readOnly = true)
    public AtletaProfileResponse buscar(UUID atletaId) {
        return paraResponse(atletaService.buscarEntidade(atletaId));
    }

    /** O atleta só altera os próprios dados de contato. Subdivisão, posição e aptidão são da equipe. */
    @Transactional
    public AtletaProfileResponse atualizar(UUID atletaId, AtualizarPerfilRequest request) {
        Atleta atleta = atletaService.buscarEntidade(atletaId);

        atletaService.alterarLogin(atleta, request.nome(), request.email());
        if (AtletaMapper.temTexto(request.dataNascimento())) {
            atleta.setDataNascimento(AtletaMapper.lerData(request.dataNascimento()));
        }
        if (request.contatoResponsavel() != null) {
            if (atleta.getResponsavel() == null) atleta.setResponsavel(new Responsavel());
            atleta.getResponsavel().setTelefone(request.contatoResponsavel());
        }
        return paraResponse(atleta);
    }

    @Transactional
    public String salvarFoto(UUID atletaId, MultipartFile file) throws IOException {
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("A foto deve ser uma imagem.");
        }
        Atleta atleta = atletaService.buscarEntidade(atletaId);
        documentoAtletaService.substituir(atleta, file, CategoriaDocumento.FOTO);
        return documentoAtletaService.fotoComoDataUri(atleta);
    }

    @Transactional
    public List<AtletaProfileResponse.DocumentoDto> salvarDocumentos(UUID atletaId, MultipartFile[] files) throws IOException {
        Atleta atleta = atletaService.buscarEntidade(atletaId);
        List<AtletaProfileResponse.DocumentoDto> salvos = new ArrayList<>();
        for (MultipartFile file : files) {
            salvos.add(AtletaMapper.paraDto(documentoAtletaService.salvar(atleta, file, CategoriaDocumento.OUTRO)));
        }
        return salvos;
    }

    @Transactional
    public void removerDocumento(UUID atletaId, UUID documentoId) {
        // Só os que o atleta enviou; o PDF principal é da gestão
        DocumentoAtleta documento = documentoAtletaRepository.findByIdAndAtletaId(documentoId, atletaId)
                .filter(doc -> doc.getCategoria() == CategoriaDocumento.OUTRO)
                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado."));
        documentoAtletaService.remover(documento);
    }

    private AtletaProfileResponse paraResponse(Atleta atleta) {
        return AtletaMapper.paraGestao(atleta).toBuilder()
                .foto(documentoAtletaService.fotoComoDataUri(atleta))
                .build();
    }
}
