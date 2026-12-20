package com.spring.todolist.service;

import com.spring.todolist.dto.TarefaRequisicaoDto;
import com.spring.todolist.dto.TarefaRespostaDto;
import com.spring.todolist.model.Tarefas;
import com.spring.todolist.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class TarefaServiceCacheIntegrationTest {

    @Autowired
    private TarefaService tarefaService;

    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void limparEstado() {
        tarefaRepository.deleteAll();
        cacheManager.getCache("tarefas").clear();
    }

    @Test
    void consultaAtualizacaoERemovalDevemManterCacheCoerente() {
        Tarefas tarefa = tarefaRepository.save(new Tarefas(null, "Inicial", "Descrição", false));

        TarefaRespostaDto primeiraConsulta = tarefaService.buscarTarefaPorId(tarefa.getId()).getBody();
        assertNotNull(primeiraConsulta);
        assertEquals("Inicial", primeiraConsulta.titulo());

        tarefaService.atualizarTarefa(
                tarefa.getId(), new TarefaRequisicaoDto("Atualizada", "Nova descrição", true));

        TarefaRespostaDto consultaAtualizada = tarefaService.buscarTarefaPorId(tarefa.getId()).getBody();
        assertNotNull(consultaAtualizada);
        assertEquals("Atualizada", consultaAtualizada.titulo());
        assertTrue(consultaAtualizada.completo());

        tarefaService.removerTarefa(tarefa.getId());
        assertEquals(404, tarefaService.buscarTarefaPorId(tarefa.getId()).getStatusCode().value());
    }
}
