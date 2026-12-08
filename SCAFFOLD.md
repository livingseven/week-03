# Week-03 脚手架验收清单

对照本周任务与交付要求，逐项打勾。前 10 项是代码/数据库，最后 2 项是团队流程。

## 一、验收清单

| # | 检查项 | 是否完成 | 备注 |
|---|---|---|---|
| 1 | 从 main 创建了 `feature/*` 个人分支 | ☐ | 见 TEAM_PR.md |
| 2 | `init.sql` 能建出 project / task 两表 | ☐ | `mysql -u root -p < init.sql` |
| 3 | 两表有基础索引（name / project_id / completed） | ☐ | `SHOW INDEX FROM 表名` |
| 4 | 有外键且 ON DELETE CASCADE | ☐ | 删项目时任务一起删 |
| 5 | 简单 ER 图 | ☐ | ER.md（Mermaid + 文字版） |
| 6 | Project CRUD 全通 | ☐ | 增/删/改/查 |
| 7 | Task CRUD 全通 | ☐ | 增/删/改/查 |
| 8 | 分页接口正确 | ☐ | `/api/tasks/page` 返回 records/total/pages |
| 9 | 条件查询可用（title/projectId/completed） | ☐ | 三个参数单独或组合都能筛 |
| 10 | 事务：创建项目 + 首任务同成功同回滚 | ☐ | `/api/projects/with-first-task` + 回滚测试 |
| 11 | 至少 8 个测试，含 1 个事务回滚测试 | ☐ | 实际 16 个 |
| 12 | 提交 ≥1 个 PR 并经组员审查合并 | ☐ | TEAM_PR.md |

## 二、本周必须交付（核对）

- ☐ `init.sql`
- ☐ 简单 ER 图（ER.md）
- ☐ Project / Task CRUD
- ☐ 分页接口
- ☐ ≥8 个测试，含事务回滚测试

## 三、验收标准（自测）

| 标准 | 怎么测 | 结果 |
|---|---|---|
| 清空数据库后能重新建表 | 先 `DROP DATABASE taskdb;` 再 `mysql < init.sql`，然后启动程序 | ☐ |
| CRUD 和分页正确 | 跑 `bash verify.sh`，或 IDEA 里 test 全绿 | ☐ |
| 事务异常会完整回滚 | `TransactionRollbackTest` 通过；抛异常后查无该记录 | ☐ |

## 四、个人版本比较表（组会上填）

| 对比项 | 我的实现 | 组员的差异 | 统一后选哪个 |
|---|---|---|---|
| 表字段设计 | | | |
| 索引选择 | | | |
| 分页参数命名 | | | |
| 事务边界划分 | | | |
