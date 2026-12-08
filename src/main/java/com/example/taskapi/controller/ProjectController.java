package com.example.taskapi.controller;

import com.example.taskapi.common.ApiResponse;
import com.example.taskapi.dto.FirstTaskRequest;
import com.example.taskapi.dto.ProjectRequest;
import com.example.taskapi.entity.Project;
import com.example.taskapi.service.ProjectService;
import com.example.taskapi.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;

    public ProjectController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @Operation(summary = "新增项目")
    @PostMapping
    public ResponseEntity<ApiResponse<Project>> create(@Valid @RequestBody ProjectRequest req) {
        Project project = projectService.create(req.getName(), req.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(project));
    }

    @Operation(summary = "项目列表")
    @GetMapping
    public ApiResponse<List<Project>> list() {
        return ApiResponse.success(projectService.list());
    }

    @Operation(summary = "项目详情")
    @GetMapping("/{id}")
    public ApiResponse<Project> detail(@PathVariable Long id) {
        return ApiResponse.success(projectService.get(id));
    }

    @Operation(summary = "修改项目")
    @PutMapping("/{id}")
    public ApiResponse<Project> update(@PathVariable Long id, @Valid @RequestBody ProjectRequest req) {
        return ApiResponse.success(projectService.update(id, req.getName(), req.getDescription()));
    }

    @Operation(summary = "删除项目（级联删除其任务）")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ApiResponse.success();
    }

    @Operation(summary = "创建项目并添加首个任务（事务）")
    @PostMapping("/with-first-task")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createWithFirstTask(
            @Valid @RequestBody FirstTaskRequest req) {
        Project project = projectService.createWithFirstTask(req);
        Map<String, Object> result = Map.of(
                "projectId", project.getId(),
                "projectName", project.getName(),
                "firstTaskTitle", req.getTaskTitle(),
                "tasks", taskService.listByProject(project.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @Operation(summary = "查看某项目下的任务")
    @GetMapping("/{id}/tasks")
    public ApiResponse<?> tasksOfProject(@PathVariable Long id) {
        return ApiResponse.success(taskService.listByProject(id));
    }
}
