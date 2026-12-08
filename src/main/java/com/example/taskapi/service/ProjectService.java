package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskapi.common.BusinessException;
import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.dto.FirstTaskRequest;
import com.example.taskapi.entity.Project;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.ProjectMapper;
import com.example.taskapi.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;

    // 构造器注入
    public ProjectService(ProjectMapper projectMapper, TaskMapper taskMapper) {
        this.projectMapper = projectMapper;
        this.taskMapper = taskMapper;
    }

    public Project create(String name, String description) {
        Project project = new Project(name, description);
        projectMapper.insert(project); // 自增 id 回填到 project.id
        return project;
    }

    public List<Project> list() {
        return projectMapper.selectList(new LambdaQueryWrapper<Project>().orderByDesc(Project::getId));
    }

    public Project get(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND, "项目 " + id + " 不存在");
        }
        return project;
    }

    public Project update(Long id, String name, String description) {
        Project project = get(id); // 不存在就抛 40401
        if (name != null && !name.isBlank()) {
            project.setName(name);
        }
        if (description != null) {
            project.setDescription(description);
        }
        projectMapper.updateById(project);
        return project;
    }

    public boolean delete(Long id) {
        get(id); // 不存在抛 40401（外键级联会删掉该项目下所有任务）
        return projectMapper.deleteById(id) > 0;
    }

    /**
     * 事务方法：创建项目 + 添加首个任务必须「全成功或全失败」。
     * 任一步抛异常（含故意触发的测试异常），整段数据库操作回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    public Project createWithFirstTask(FirstTaskRequest req) {
        Project project = new Project(req.getProjectName(), req.getProjectDescription());
        projectMapper.insert(project);

        Task firstTask = new Task(project.getId(), req.getTaskTitle(), "由事务自动创建的首个任务");
        taskMapper.insert(firstTask);

        // 让调用方既能拿到项目，也能知道首个任务 id（项目对象本身不带任务，故用返回值封装见 Controller）
        return project;
    }

    // 供事务测试使用：插入项目后立刻抛异常，验证项目不会留在数据库
    @Transactional(rollbackFor = Exception.class)
    public Long createProjectThenThrow(String name) {
        Project project = new Project(name, "这个事务应当回滚");
        projectMapper.insert(project);
        throw new IllegalStateException("故意抛异常，验证事务回滚");
    }
}
