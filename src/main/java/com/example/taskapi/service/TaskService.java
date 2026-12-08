package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.taskapi.common.BusinessException;
import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.TaskMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskMapper taskMapper;
    private final ProjectService projectService;

    public TaskService(TaskMapper taskMapper, ProjectService projectService) {
        this.taskMapper = taskMapper;
        this.projectService = projectService;
    }

    public Task create(Long projectId, String title, String description) {
        // 校验所属项目存在（否则外键约束会报不友好的错误）
        projectService.get(projectId);
        Task task = new Task(projectId, title, description);
        taskMapper.insert(task);
        return task;
    }

    public List<Task> list() {
        return taskMapper.selectList(new LambdaQueryWrapper<Task>().orderByDesc(Task::getId));
    }

    public Task get(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND, "任务 " + id + " 不存在");
        }
        return task;
    }

    public Task update(Long id, String title, String description, Boolean completed) {
        Task task = get(id);
        if (title != null && !title.isBlank()) {
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (completed != null) {
            task.setCompleted(completed);
        }
        taskMapper.updateById(task);
        return task;
    }

    public boolean delete(Long id) {
        get(id);
        return taskMapper.deleteById(id) > 0;
    }

    /**
     * 分页 + 条件查询：
     * pageNo/pageSize 控制分页；projectId、completed、title 三个可选条件。
     * LambdaQueryWrapper 的 eq/like 带条件参数：条件为 false 时不拼接该 WHERE，实现「可选筛选」。
     */
    public IPage<Task> page(long pageNo, long pageSize, Long projectId, Boolean completed, String title) {
        Page<Task> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Task> qw = new LambdaQueryWrapper<Task>()
                .eq(projectId != null, Task::getProjectId, projectId)
                .eq(completed != null, Task::getCompleted, completed)
                .like(title != null && !title.isBlank(), Task::getTitle, title)
                .orderByDesc(Task::getId);
        return taskMapper.selectPage(page, qw);
    }

    public List<Task> listByProject(Long projectId) {
        projectService.get(projectId); // 项目不存在则 404
        return taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getProjectId, projectId)
                .orderByDesc(Task::getId));
    }
}
