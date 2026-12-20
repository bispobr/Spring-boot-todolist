package com.spring.todolist.controller;

import com.spring.todolist.dto.TarefaRequisicaoDto;
import com.spring.todolist.dto.TarefaRespostaDto;
import com.spring.todolist.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/tarefas")
public class TarefaController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "titulo", "descricao", "completo");
    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    @Operation(description = "Lista tarefas de forma paginada.")
    @ApiResponse(responseCode = "200", description = "Listagem bem-sucedida")
    public ResponseEntity<Page<TarefaRespostaDto>> getTodasTarefas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        String requestedProperty = sort.length == 0 ? "id" : sort[0];
        String property = SORTABLE_FIELDS.contains(requestedProperty) ? requestedProperty : "id";
        Sort.Direction direction = sort.length > 1 && "desc".equalsIgnoreCase(sort[1])
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, property));
        return ResponseEntity.ok(tarefaService.listarTodasTarefas(pageable));
    }

    @GetMapping("/{id}")
    @Operation(description = "Consulta uma tarefa pelo identificador.")
    @ApiResponse(responseCode = "200", description = "Consulta bem-sucedida")
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada")
    public ResponseEntity<TarefaRespostaDto> getTarefaById(@PathVariable Long id) {
        return tarefaService.buscarTarefaPorId(id);
    }

    @PostMapping
    @Operation(description = "Cadastra uma nova tarefa.")
    @ApiResponse(responseCode = "201", description = "Cadastro bem-sucedido")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    public ResponseEntity<TarefaRespostaDto> criarTarefa(@Valid @RequestBody TarefaRequisicaoDto tarefa) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.cadastarNovaTarefa(tarefa));
    }

    @PutMapping("/{id}")
    @Operation(description = "Atualiza uma tarefa existente.")
    @ApiResponse(responseCode = "200", description = "Atualização bem-sucedida")
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada")
    public ResponseEntity<TarefaRespostaDto> atualizarTarefa(
            @PathVariable Long id, @Valid @RequestBody TarefaRequisicaoDto tarefa) {
        return tarefaService.atualizarTarefa(id, tarefa);
    }

    @DeleteMapping("/{id}")
    @Operation(description = "Remove uma tarefa.")
    @ApiResponse(responseCode = "204", description = "Remoção bem-sucedida")
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada")
    public ResponseEntity<Object> apagarTarefa(@PathVariable Long id) {
        return tarefaService.removerTarefa(id);
    }
}
