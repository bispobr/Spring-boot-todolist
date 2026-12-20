package com.spring.todolist.service;

import com.spring.todolist.dto.TarefaRequisicaoDto;
import com.spring.todolist.dto.TarefaRespostaDto;
import com.spring.todolist.mapper.TarefaMapper;
import com.spring.todolist.model.Tarefas;
import com.spring.todolist.repository.TarefaRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final TarefaMapper mapper;

    public TarefaService(TarefaRepository tarefaRepository, TarefaMapper mapper) {
        this.tarefaRepository = tarefaRepository;
        this.mapper = mapper;
    }

    public Page<TarefaRespostaDto> listarTodasTarefas(Pageable pageable) {
        return tarefaRepository.findAll(pageable).map(mapper::paraDTOResposta);
    }

    @Cacheable(value = "tarefas", key = "#id", unless = "#result.statusCode.value() == 404")
    public ResponseEntity<TarefaRespostaDto> buscarTarefaPorId(Long id) {
        return tarefaRepository.findById(id)
                .map(tarefa -> ResponseEntity.ok(mapper.paraDTOResposta(tarefa)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public TarefaRespostaDto cadastarNovaTarefa(TarefaRequisicaoDto tarefaRequisicao) {
        Tarefas novaTarefa = mapper.paraTarefa(tarefaRequisicao);
        return mapper.paraDTOResposta(tarefaRepository.save(novaTarefa));
    }

    @CachePut(value = "tarefas", key = "#id", unless = "#result.statusCode.value() == 404")
    public ResponseEntity<TarefaRespostaDto> atualizarTarefa(Long id, TarefaRequisicaoDto tarefaInformacao) {
        return tarefaRepository.findById(id)
                .map(tarefa -> {
                    tarefa.setTitulo(tarefaInformacao.titulo());
                    tarefa.setDescricao(tarefaInformacao.descricao());
                    tarefa.setCompleto(Boolean.TRUE.equals(tarefaInformacao.completo()));
                    Tarefas tarefaAtualizada = tarefaRepository.save(tarefa);
                    return ResponseEntity.ok(mapper.paraDTOResposta(tarefaAtualizada));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @CacheEvict(value = "tarefas", key = "#id")
    public ResponseEntity<Object> removerTarefa(Long id) {
        Optional<Tarefas> tarefa = tarefaRepository.findById(id);
        if (tarefa.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        tarefaRepository.delete(tarefa.get());
        return ResponseEntity.noContent().build();
    }
}
