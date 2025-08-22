package com.techchallenge.Barricade.controller;

import com.techchallenge.Barricade.dto.PageResponse;
import com.techchallenge.Barricade.dto.TaskDto;
import com.techchallenge.Barricade.model.TaskStatus;
import com.techchallenge.Barricade.service.TaskService;
import com.techchallenge.Barricade.model.Task;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    //WITH AUTH
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List my tasks with auth", description = "Requires JWT")
    @GetMapping({"/"})
    public List<TaskDto> list() {
        List<Task> taskList = taskService.listMyTasks();
        return taskList.stream().map(TaskController::toDto).collect(Collectors.toList());
    }

    //WITHOUT AUTH
    @Operation(summary = "Search tasks without auth", description = "Public, paginated")
    @GetMapping
    public PageResponse<TaskDto> list(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) TaskStatus status,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<Task> page = taskService.publicSearch(userId, status, pageable);
        return toDto(page);
    }
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<TaskDto> create(@Valid @RequestBody TaskDto body) {
        Task task = taskService.createTask(body);
        return ResponseEntity.created(URI.create("/api/tasks/" + task.getId())).body(toDto(task));
    }

    @SecurityRequirement(name = "bearerAuth")
   @GetMapping("/{id}")
    public TaskDto get(@PathVariable UUID id) {
       Task task = taskService.get(id);
        return toDto(task);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public TaskDto update(@PathVariable UUID id, @Valid @RequestBody TaskDto body) {
        Task task = taskService.updateTask(id , body);
        return toDto(task);
    }

    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static TaskDto toDto(Task task) {
        TaskDto taskDto = new TaskDto();
        taskDto.setId(task.getId());
        taskDto.setTitle(task.getTitle());
        taskDto.setDescription(task.getDescription());
        taskDto.setStatus(task.getStatus());
        return  taskDto;
    }

    private static PageResponse<TaskDto> toDto(Page<Task> page) {
        List<TaskDto> content = page.getContent().stream().map(TaskController::toDto).toList();
        return new PageResponse<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast());
    }
}

