package com.br.Repository;

import com.br.Entity.Atleta.DocumentoAtleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DocumentoAtletaRepository extends JpaRepository<DocumentoAtleta, UUID> {

    // Só encontra o documento se ele for do atleta informado
    Optional<DocumentoAtleta> findByIdAndAtletaId(UUID id, UUID atletaId);

    Optional<DocumentoAtleta> findByUrl(String url);
}
