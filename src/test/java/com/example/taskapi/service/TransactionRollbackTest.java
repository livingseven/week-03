package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskapi.entity.Project;
import com.example.taskapi.mapper.ProjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// 事务回滚测试：验证「项目插入 + 异常」整段回滚，数据库不留脏数据
@SpringBootTest
@ActiveProfiles("test")
class TransactionRollbackTest {

    @Autowired ProjectService projectService;
    @Autowired ProjectMapper projectMapper;
    @Autowired PlatformTransactionManager transactionManager;

    @BeforeEach
    void clean() {
        projectMapper.delete(null);
    }

    @Test
    void shouldRollbackProjectWhenExceptionThrown() {
        String name = "回滚测试项目";

        // 用事务模板包住调用：方法内部抛异常时，模板会把事务整体回滚
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        assertThatThrownBy(() -> template.executeWithoutResult(
                status -> projectService.createProjectThenThrow(name)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("故意抛异常");

        // 关键断言：异常之后，这条项目记录不存在 —— 说明 insert 被回滚了
        Long count = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getName, name));
        assertThat(count).isZero();
    }

    @Test
    void shouldCommitWhenNoException() {
        // 对照组：没有异常时，insert 应当正常提交
        Long before = projectMapper.selectCount(null);
        projectService.create("正常提交项目", "d");
        Long after = projectMapper.selectCount(null);
        assertThat(after).isEqualTo(before + 1);
    }
}
