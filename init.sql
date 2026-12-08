-- ============================================================
-- Week-03 建表脚本（MySQL 8）
-- 用法：mysql -u root -p < init.sql  或在 MySQL 客户端里 source
-- 验收点：清空数据库后重新执行本文件即可完整重建
-- ============================================================

CREATE DATABASE IF NOT EXISTS taskdb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taskdb;

-- 先删子表再删父表，避免外键约束报错
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS project;

-- 项目表（父表）
CREATE TABLE project (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '项目 id',
    name        VARCHAR(100) NOT NULL COMMENT '项目名称',
    description VARCHAR(500) DEFAULT NULL COMMENT '项目描述',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    -- 基础索引 1：按名称查项目
    KEY idx_project_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 任务表（子表）
CREATE TABLE task (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务 id',
    project_id  BIGINT       NOT NULL COMMENT '所属项目 id',
    title       VARCHAR(200) NOT NULL COMMENT '任务标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '任务描述',
    completed   TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否完成：0 否 1 是',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    -- 基础索引 2：按项目查任务（列表、分页常用）
    KEY idx_task_project_id (project_id),
    -- 基础索引 3：按完成状态查任务（条件查询常用）
    KEY idx_task_completed (completed),
    -- 外键：任务必须属于一个项目；删项目时级联删任务
    CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- ============================================================
-- 简单 ER 关系（文字版，详细图见 ER.md）：
--   project (1) ──────< (N) task
--   project.id  =  task.project_id
--   一个项目下有多个任务；任务不能脱离项目单独存在（外键 + 级联删除）
-- ============================================================

-- 可选：插入两条示例数据，方便启动后直接看分页效果
-- INSERT INTO project (name, description) VALUES ('示例项目', '用于演示');
-- INSERT INTO task (project_id, title, description) VALUES (1, '写周报', '周五前完成');
