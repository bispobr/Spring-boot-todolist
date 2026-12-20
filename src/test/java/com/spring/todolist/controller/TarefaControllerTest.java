package com.spring.todolist.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.todolist.dto.TarefaRequisicaoDto;
import com.spring.todolist.dto.TarefaRespostaDto;
import com.spring.todolist.service.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TarefaControllerTest {

    @Mock
    private TarefaService tarefaService;

    @InjectMocks
    private TarefaController tarefaController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(tarefaController).build();
    }

    @Test
    void getTodasTarefas_DeveRetornarPaginaComStatus200() throws Exception {
        TarefaRespostaDto tarefa = new TarefaRespostaDto(1L, "Teste", "Descrição", false);
        Page<TarefaRespostaDto> pagina = new PageImpl<>(List.of(tarefa), PageRequest.of(0, 20), 1);
        when(tarefaService.listarTodasTarefas(any())).thenReturn(pagina);

        mockMvc.perform(get("/api/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(20));
        verify(tarefaService).listarTodasTarefas(any());
    }

    @Test
    void getTodasTarefas_DeveLimitarTamanhoDaPagina() throws Exception {
        when(tarefaService.listarTodasTarefas(any())).thenReturn(Page.empty(PageRequest.of(0, 100)));
        mockMvc.perform(get("/api/tarefas").param("size", "500"))
                .andExpect(status().isOk());
        verify(tarefaService).listarTodasTarefas(argThat(pageable -> pageable.getPageSize() == 100));
    }

    @Test
    void buscarTarefaPorId_DeveRetornarDto() throws Exception {
        TarefaRespostaDto dto = new TarefaRespostaDto(1L, "Teste", "Descrição", false);
        when(tarefaService.buscarTarefaPorId(1L)).thenReturn(ResponseEntity.ok(dto));
        mockMvc.perform(get("/api/tarefas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Teste"));
    }

    @Test
    void criarTarefa_DeveRetornar201() throws Exception {
        TarefaRequisicaoDto requisicao = new TarefaRequisicaoDto("Nova", "Descrição", true);
        TarefaRespostaDto resposta = new TarefaRespostaDto(1L, "Nova", "Descrição", true);
        when(tarefaService.cadastarNovaTarefa(requisicao)).thenReturn(resposta);

        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.completo").value(true));
    }

    @Test
    void atualizarTarefa_DeveRetornar200() throws Exception {
        TarefaRequisicaoDto requisicao = new TarefaRequisicaoDto("Atualizada", "Descrição", true);
        TarefaRespostaDto resposta = new TarefaRespostaDto(1L, "Atualizada", "Descrição", true);
        when(tarefaService.atualizarTarefa(eq(1L), any(TarefaRequisicaoDto.class)))
                .thenReturn(ResponseEntity.ok(resposta));

        mockMvc.perform(put("/api/tarefas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Atualizada"));
    }

    @Test
    void apagarTarefa_DeveRetornar204() throws Exception {
        when(tarefaService.removerTarefa(1L)).thenReturn(ResponseEntity.noContent().build());
        mockMvc.perform(delete("/api/tarefas/1")).andExpect(status().isNoContent());
    }
}
