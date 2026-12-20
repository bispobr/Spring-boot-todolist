package com.spring.todolist.mapper;

import com.spring.todolist.dto.TarefaRequisicaoDto;
import com.spring.todolist.dto.TarefaRespostaDto;
import com.spring.todolist.model.Tarefas;
import org.springframework.stereotype.Component;

@Component
public class TarefaMapper {

    public Tarefas paraTarefa(TarefaRequisicaoDto dto) {
        Tarefas tarefa = new Tarefas();
        tarefa.setTitulo(dto.titulo());
        tarefa.setDescricao(dto.descricao());
        tarefa.setCompleto(Boolean.TRUE.equals(dto.completo()));
        return tarefa;
    }

    public TarefaRespostaDto paraDTOResposta(Tarefas tarefa) {
        return new TarefaRespostaDto(
                tarefa.getId(), tarefa.getTitulo(), tarefa.getDescricao(), tarefa.isCompleto());
    }
}
