package com.br.Repository;

import com.br.Entity.Atleta.Responsavel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ResponsavelRepository extends JpaRepository<Responsavel, UUID> {
    Optional<Responsavel> findByCpf(String cpf);
}
