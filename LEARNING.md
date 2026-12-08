# Week-03 知识点（大白话版）

## 1. 建表与索引（init.sql）

- **表**：`project`（项目）是父表，`task`（任务）是子表，一个项目多个任务。
- **外键**：`task.project_id` 指向 `project.id`，加 `ON DELETE CASCADE`——删项目时任务跟着删，不会留下一堆没人要的孤儿任务。
- **索引是什么**：书的目录。没有索引，找「标题含某字」的任务要一页页翻（全表扫描）；建了索引就像直接翻到那一章。本周转的三个索引：`project.name`、`task.project_id`、`task.completed`，对应最常用的三种查询。
- **索引不是越多越好**：每建一个索引，插入/更新时都要多维护一份目录，所以只给「经常用来查的字段」建。

## 2. MyBatis-Plus 的 Entity / Mapper / CRUD

- **Entity**：一个 Java 类对应一张表，`@TableName("task")` 告诉 MP 这张类映射到哪张表；字段驼峰 `projectId` 自动对应下划线列 `project_id`。
- **Mapper**：接口继承 `BaseMapper<Task>`，就白送了 `insert / deleteById / updateById / selectById / selectList / selectPage` 一堆方法，**一行 SQL 都不用写**。
- **为什么能不写 SQL**：MP 根据 Entity 上的注解，在运行时帮你拼出 `SELECT * FROM task WHERE id = ?` 这类语句。简单 CRUD 它全包了，复杂多表查询才需要自己写 XML。

## 3. 分页 + 条件查询

- **假分页 vs 真分页**：不加分页插件时，`selectPage` 是把全表查到内存再截取，数据一多就慢；加了 `PaginationInnerInterceptor` 后，真的在 SQL 后面拼 `LIMIT 2, 10`，只从数据库取这一页——这才是真分页。
- **条件查询**：`LambdaQueryWrapper` 像搭积木：
  ```java
  .eq(projectId != null, Task::getProjectId, projectId)   // 传了 projectId 才加这个条件
  .like(title != null && !title.isBlank(), Task::getTitle, title) // 标题模糊匹配
  ```
  每个条件第一个参数是布尔，false 就不拼进 WHERE，所以前端不传某个参数就等于「不过滤」。
- **返回结构**：`IPage` 里有 `records`（这一页数据）、`total`（总数）、`pages`（总页数）、`current/size`（当前页/每页条数）。

## 4. @Transactional 事务

- **一句话**：几步数据库操作「要么全成功，要么全当没发生过」。
- **本周场景**：创建项目 + 给这个项目加第一个任务，是两件事。如果项目建好了、任务却因故失败，就会留下一个空项目这种脏数据。加 `@Transactional` 后，只要中间任何一步抛异常，两步一起回滚。
- **怎么验证回滚**：`TransactionRollbackTest` 里故意在插入项目后抛异常，然后查数据库——那条项目记录**查不到**，说明回滚成功。这就是验收标准里「事务异常会完整回滚」的证据。
- **一个坑**：`@Transactional` 要靠「Spring 帮你调用」才生效。如果在同一个类里用 `this.xxx()` 调自己带事务的方法，事务会失效（代理没介入）。本项目的调用都是跨类（Controller → Service → Mapper），没问题。

## 5. 团队 Git（分支 + PR）

见 `TEAM_PR.md`。核心：从 main 切 `feature/你的名字` 分支做开发，推上去开 PR，组员审过再合并，最后打 `week-03` 标签。这样 main 上永远是审过能跑的代码。
