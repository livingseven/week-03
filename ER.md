# Week-03 ER 图（Project 与 Task）

## 关系一句话

**一个项目（project）下面有多个任务（task）；任务不能脱离项目单独存在。**

## 图示（Mermaid，GitHub / 支持 Mermaid 的编辑器可直接渲染）

```mermaid
erDiagram
    PROJECT ||--o{ TASK : "包含（1:N）"
    PROJECT {
        BIGINT id PK "自增主键"
        VARCHAR name "项目名（有索引 idx_project_name）"
        VARCHAR description "项目描述"
        DATETIME created_at "创建时间"
        DATETIME updated_at "更新时间"
    }
    TASK {
        BIGINT id PK "自增主键"
        BIGINT project_id FK "所属项目（有索引 idx_task_project_id）"
        VARCHAR title "任务标题"
        VARCHAR description "任务描述"
        TINYINT completed "是否完成（有索引 idx_task_completed）"
        DATETIME created_at "创建时间"
        DATETIME updated_at "更新时间"
    }
```

## 文字版（任何环境都能看）

```
   project (1) ──────────< (N) task
   ┌────────────────┐         ┌────────────────────┐
   │ id  (PK)       │◄────────│ project_id  (FK)   │
   │ name           │         │ id  (PK)           │
   │ description    │         │ title              │
   │ created_at     │         │ description        │
   │ updated_at     │         │ completed          │
   └────────────────┘         │ created_at         │
                              │ updated_at         │
                              └────────────────────┘
```

## 三件事说清

1. **主键**：两张表都用自增 `BIGINT id`（MyBatis-Plus 的 `IdType.AUTO`）。
2. **外键**：`task.project_id → project.id`，并设 `ON DELETE CASCADE`——删项目时它下面的任务自动一起删，不会留孤儿数据。
3. **索引**：`project.name`、`task.project_id`、`task.completed` 各建一个普通索引，对应「按名字找项目」「按项目找任务」「按完成状态筛选」这三个高频查询。这就是本周说的「基础索引」。
