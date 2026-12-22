package com.br.Repository;

import com.br.Dto.Response.DocumentoFuncionarioResponse;
import com.br.Entity.DocumentoFuncionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface DocumentoFuncionarioRepository extends JpaRepository<DocumentoFuncionario, UUID> {

    /** Não carrega o conteúdo dos PDFs. */
    @Query("""
            SELECT new com.br.Dto.Response.DocumentoFuncionarioResponse(d.id, d.descricao, d.nomeArquivo, d.dataUpload)
            FROM DocumentoFuncionario d ORDER BY d.dataUpload DESC
            """)
    List<DocumentoFuncionarioResponse> listarSemConteudo();
}
