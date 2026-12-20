package com.spring.todolist.service;

import com.spring.todolist.dto.TarefaRequisicaoDto;
import com.spring.todolist.dto.TarefaRespostaDto;
import com.spring.todolist.mapper.TarefaMapper;
import com.spring.todolist.model.Tarefas;
import com.spring.todolist.repository.TarefaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private TarefaMapper mapper;

    @InjectMocks
    private TarefaService tarefaService;

    private TarefaRespostaDto resposta(Tarefas tarefa) {
        return new TarefaRespostaDto(tarefa.getId(), tarefa.getTitulo(), tarefa.getDescricao(), tarefa.isCompleto());
    }

    @Test
    void listarTodasTarefas_DeveRetornarPaginaDeDtos() {
        Tarefas tarefa = new Tarefas(1L, "Tarefa", "Descrição", false);
        Page<Tarefas> pagina = new PageImpl<>(List.of(tarefa), PageRequest.of(0, 20), 1);
        when(tarefaRepository.findAll(PageRequest.of(0, 20))).thenReturn(pagina);
        when(mapper.paraDTOResposta(tarefa)).thenReturn(resposta(tarefa));

        Page<TarefaRespostaDto> resultado = tarefaService.listarTodasTarefas(PageRequest.of(0, 20));

        assertEquals(1, resultado.getTotalElements());
        assertEquals(1L, resultado.getContent().get(0).id());
    }

    @Test
    void buscarTarefaPorId_DeveRetornarDto() {
        Tarefas tarefa = new Tarefas(1L, "Tarefa", "Descrição", false);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));
        when(mapper.paraDTOResposta(tarefa)).thenReturn(resposta(tarefa));

        ResponseEntity<TarefaRespostaDto> resultado = tarefaService.buscarTarefaPorId(1L);

        assertEquals(HttpStatus.OK, resultado.getStatusCode());
        assertEquals(1L, resultado.getBody().id());
    }

    @Test
    void buscarTarefaPorId_QuandoAusente_DeveRetornar404() {
        when(tarefaRepository.findById(404L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, tarefaService.buscarTarefaPorId(404L).getStatusCode());
    }

    @Test
    void cadastrarNovaTarefa_DevePersistirEMapearResposta() {
        TarefaRequisicaoDto requisicao = new TarefaRequisicaoDto("Título", "Descrição", true);
        Tarefas nova = new Tarefas(null, "Título", "Descrição", true);
        Tarefas salva = new Tarefas(1L, "Título", "Descrição", true);
        TarefaRespostaDto dto = resposta(salva);
        when(mapper.paraTarefa(requisicao)).thenReturn(nova);
        when(tarefaRepository.save(nova)).thenReturn(salva);
        when(mapper.paraDTOResposta(salva)).thenReturn(dto);

        assertEquals(dto, tarefaService.cadastarNovaTarefa(requisicao));
    }

    @Test
    void atualizarTarefa_DeveRetornarDto() {
        Tarefas existente = new Tarefas(1L, "Antigo", "Descrição antiga", false);
        Tarefas atualizada = new Tarefas(1L, "Novo", "Descrição nova", true);
        TarefaRequisicaoDto requisicao = new TarefaRequisicaoDto("Novo", "Descrição nova", true);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tarefaRepository.save(any(Tarefas.class))).thenReturn(atualizada);
        when(mapper.paraDTOResposta(atualizada)).thenReturn(resposta(atualizada));

        ResponseEntity<TarefaRespostaDto> resultado = tarefaService.atualizarTarefa(1L, requisicao);

        assertEquals(HttpStatus.OK, resultado.getStatusCode());
        assertTrue(resultado.getBody().completo());
    }

    @Test
    void atualizarTarefa_QuandoAusente_DeveRetornar404() {
        when(tarefaRepository.findById(404L)).thenReturn(Optional.empty());
        ResponseEntity<TarefaRespostaDto> resultado = tarefaService.atualizarTarefa(
                404L, new TarefaRequisicaoDto("Título", "Descrição", false));
        assertEquals(HttpStatus.NOT_FOUND, resultado.getStatusCode());
    }

    @Test
    void removerTarefa_DeveRemoverQuandoExiste() {
        Tarefas tarefa = new Tarefas(1L, "Título", "Descrição", false);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));
        assertEquals(HttpStatus.NO_CONTENT, tarefaService.removerTarefa(1L).getStatusCode());
        verify(tarefaRepository).delete(tarefa);
    }

    @Test
    void removerTarefa_QuandoAusente_DeveRetornar404() {
        when(tarefaRepository.findById(404L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, tarefaService.removerTarefa(404L).getStatusCode());
    }
}
