package com.example.taskapi.controller;

import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.entity.Project;
import com.example.taskapi.mapper.ProjectMapper;
import com.example.taskapi.service.ProjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ProjectMapper projectMapper;
    @Autowired com.example.taskapi.mapper.TaskMapper taskMapper;
    @Autowired ProjectService projectService;

    @BeforeEach
    void clean() {
        // 每个用例前清空两张表，保证测试互相独立（H2 内存库）
        // 先删子表任务，再删父表项目（避免外键约束干扰）
        taskMapper.delete(null);
        projectMapper.delete(null);
    }

    @Test
    void createProject_success_returns201AndId() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"项目A\",\"description\":\"描述A\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.name").value("项目A"))
                .andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("timestamp");
    }

    @Test
    void createProject_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \",\"description\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
    }

    @Test
    void listProjects_returnsWrappedArray() throws Exception {
        projectService.create("项目B", "b");
        projectService.create("项目C", "c");
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void detailProject_notFound_returns40401() throws Exception {
        mockMvc.perform(get("/api/projects/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.PROJECT_NOT_FOUND.getCode()));
    }

    @Test
    void updateProject_changesName() throws Exception {
        Project p = projectService.create("旧名", "d");
        mockMvc.perform(put("/api/projects/" + p.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新名\",\"description\":\"d2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("新名"));
    }

    @Test
    void deleteProject_success() throws Exception {
        Project p = projectService.create("待删", "d");
        mockMvc.perform(delete("/api/projects/" + p.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void createWithFirstTask_commit_bothPersisted() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "projectName", "事务项目",
                "projectDescription", "desc",
                "taskTitle", "首个任务"));
        MvcResult result = mockMvc.perform(post("/api/projects/with-first-task")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.projectId").exists())
                .andExpect(jsonPath("$.data.tasks.length()").value(1))
                .andExpect(jsonPath("$.data.tasks[0].title").value("首个任务"))
                .andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("首个任务");
    }
}
