package com.br.Repository;

import com.br.Dto.Response.AtletaResumoResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Enums.StatusAtleta;
import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AtletaRepository extends JpaRepository<Atleta, UUID> {

    Optional<Atleta> findByUsuarioId(UUID usuarioId);

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, UUID id);

    @EntityGraph(attributePaths = {"usuario", "responsavel", "fichaSaude", "dadosEscolares"})
    List<Atleta> findAllByStatus(StatusAtleta status);

    @EntityGraph(attributePaths = "usuario")
    List<Atleta> findAllBySubDivisaoAndStatus(SubDivisao subDivisao, StatusAtleta status);

    // Consultas leves, direto nos campos necessários

    @Query("SELECT new com.br.Dto.Response.AtletaResumoResponse(a.id, u.nome, a.subDivisao, a.posicao, u.email) " +
            "FROM Atleta a JOIN a.usuario u WHERE a.status = com.br.Enums.StatusAtleta.ATIVO ORDER BY u.nome")
    List<AtletaResumoResponse> listarResumo();

    @Query("SELECT DISTINCT a.subDivisao FROM Atleta a " +
            "WHERE a.subDivisao IS NOT NULL AND a.status = com.br.Enums.StatusAtleta.ATIVO")
    List<SubDivisao> listarSubDivisoes();

    @Query("SELECT DISTINCT a.posicao FROM Atleta a " +
            "WHERE a.posicao IS NOT NULL AND a.status = com.br.Enums.StatusAtleta.ATIVO")
    List<Posicao> listarPosicoes();
}
