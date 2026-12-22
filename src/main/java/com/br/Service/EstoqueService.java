package com.br.Service;

import com.br.Dto.Request.EstoqueRequest;
import com.br.Dto.Response.EstoqueResponse;
import com.br.Entity.Estoque;
import com.br.Repository.EstoqueRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Itens do estoque do clube. */
@Service
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;

    public EstoqueService(EstoqueRepository estoqueRepository) {
        this.estoqueRepository = estoqueRepository;
    }

    @Transactional(readOnly = true)
    public List<EstoqueResponse> listar() {
        return estoqueRepository.findAll().stream().map(EstoqueResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EstoqueResponse buscarPorId(UUID id) {
        return EstoqueResponse.de(buscarEntidade(id));
    }

    @Transactional
    public EstoqueResponse cadastrar(EstoqueRequest request) {
        if (request.justificativa() == null) {
            throw new IllegalArgumentException("A justificativa é obrigatória.");
        }
        Estoque item = new Estoque();
        item.setNome(request.nome());
        item.setQuantidade(request.quantidade());
        item.setJustificativa(request.justificativa());
        item.setData(request.data());
        return EstoqueResponse.de(estoqueRepository.save(item));
    }

    @Transactional
    public EstoqueResponse atualizar(UUID id, EstoqueRequest request) {
        Estoque item = buscarEntidade(id);
        item.setNome(request.nome());
        item.setQuantidade(request.quantidade());
        if (request.justificativa() != null) item.setJustificativa(request.justificativa());
        if (request.data() != null) item.setData(request.data());
        return EstoqueResponse.de(item);
    }

    @Transactional
    public void deletar(UUID id) {
        estoqueRepository.delete(buscarEntidade(id));
    }

    private Estoque buscarEntidade(UUID id) {
        return estoqueRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Item não encontrado."));
    }
}
