# Week-03 · MyBatis-Plus + MySQL + 分页 + 事务

内存版 Task API 升级为**数据库版**：数据存进 MySQL，用 MyBatis-Plus 做 CRUD，支持分页、条件查询，并把「创建项目 + 首个任务」放进一个事务。

## 1. 技术栈与版本（已核对可兼容）

| 组件 | 版本 | 说明 |
|---|---|---|
| JDK | 17 | Spring Boot 3.4 最低要求 |
| Spring Boot | 3.4.13 | 沿用 Week-02 已验证版本（3.4.0~3.4.6 有 springdoc 映射 bug） |
| MyBatis-Plus | 3.5.7 | 必须用 `mybatis-plus-spring-boot3-starter`（Boot 3 专用） |
| MySQL 驱动 | mysql-connector-j 9.1.0 | 连 MySQL 8 |
| springdoc | 2.8.15 | Swagger 接口文档 |
| H2 | Boot 管理版本 | **仅测试用**，让 `mvn test` 不依赖 MySQL |

## 2. 目录结构

```
task-api-week03/
├── init.sql                  # MySQL 建表脚本（交付物，清空库后靠它重建）
├── ER.md                     # 简单 ER 图
├── api-test.http             # 接口请求集合
├── verify.sh                 # 一键：跑测试 + 打包
├── README.md / LEARNING.md / SCAFFOLD.md / TEAM_PR.md
├── .github/workflows/ci.yml  # CI：push/PR 自动跑测试
└── src/
    ├── main/java/com/example/taskapi/
    │   ├── common/           # ApiResponse / ErrorCode / BusinessException / GlobalExceptionHandler
    │   ├── config/           # MybatisPlusConfig（分页插件）/ OpenApiConfig
    │   ├── entity/           # Project / Task
    │   ├── mapper/           # ProjectMapper / TaskMapper（继承 BaseMapper，零 XML）
    │   ├── dto/              # ProjectRequest / TaskRequest / FirstTaskRequest
    │   ├── service/          # ProjectService（含事务）/ TaskService（含分页）
    │   └── controller/       # Health / Project / Task Controller
    └── main/resources/
        ├── application.yml       # 主配置：连 MySQL（可用环境变量覆盖）
        ├── application-test.yml  # 测试配置：H2 内存库
        └── init.sql              # 同根目录那份，放一份在 classpath 方便查找
```

### 第 0 步：确认 JDK 17

```bash
java -version      # 显示 17.x 即可；不是就请装 JDK 17
```

### 第 1 步：装 MySQL 并启动

```bash
sudo apt update
sudo apt install mysql-server -y
sudo systemctl start mysql
sudo mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root';"
```

> 上面把 root 密码设成 `root`，和项目默认配置一致。想用别的密码就记着，下一步用环境变量传给程序。

### 第 2 步：执行建表脚本

在本机把 `init.sql` 拷到那台电脑，然后：

```bash
mysql -u root -proot < init.sql
```

看到没有任何报错就建好了。验证一下：

```bash
mysql -u root -proot -e "USE taskdb; SHOW TABLES;"
# 应输出：project  task
```

### 第 3 步：跑测试（不需要 MySQL，H2 内存库）

```bash
unzip task-api-week03.zip && cd task-api-week03
bash verify.sh
```

`verify.sh` 会依次跑测试、打包。**应看到 `Tests run: 16, Failures: 0, Errors: 0` 和 `BUILD SUCCESS`**，产物是 `target/task-api-0.3.0-SNAPSHOT.jar`。

> 若提示找不到 `mvn`：用 IDEA 右侧 Maven 面板双击 `Lifecycle → test` / `package` 代替；想用命令行就 `sudo apt install maven`。

### 第 4 步：启动程序（需要 MySQL）

```bash
# 密码不是 root 的话，用环境变量覆盖（不用改代码）
export DB_PASSWORD=你的密码
java -jar target/task-api-0.3.0-SNAPSHOT.jar
```

看到 `Tomcat started on port 8080` 就成了。打开 <http://localhost:8080/swagger-ui.html> 能看到 6 类接口。

## 4. 接口一览（统一返回 `{code, message, data, timestamp}`）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/health` | 健康检查 |
| POST | `/api/projects` | 新增项目 |
| GET | `/api/projects` | 项目列表 |
| GET | `/api/projects/{id}` | 项目详情（不存在 404/40401） |
| PUT | `/api/projects/{id}` | 修改项目 |
| DELETE | `/api/projects/{id}` | 删除项目（级联删任务） |
| POST | `/api/projects/with-first-task` | **事务**：创建项目 + 首个任务 |
| GET | `/api/projects/{id}/tasks` | 某项目下的任务 |
| POST | `/api/tasks` | 新增任务 |
| GET | `/api/tasks` | 任务列表 |
| GET | `/api/tasks/page?pageNo=1&pageSize=10&projectId=&completed=&title=` | **分页 + 条件查询** |
| GET | `/api/tasks/{id}` | 任务详情（不存在 404/40402） |
| PUT | `/api/tasks/{id}` | 修改任务（需传全字段） |
| DELETE | `/api/tasks/{id}` | 删除任务 |

## 5. 关键实现说明

- **建表与索引**：见 `init.sql` 和 `ER.md`。两张表一对多，外键 `ON DELETE CASCADE`，三个普通索引。
- **CRUD**：`Mapper` 继承 `BaseMapper`，Service 调 `insert/selectById/updateById/deleteById`，不用写一行 SQL。
- **分页**：`MybatisPlusConfig` 注册 `PaginationInnerInterceptor(DbType.MYSQL)`；`TaskService.page()` 用 `Page + LambdaQueryWrapper` 生成 `LIMIT` 真分页。
- **条件查询**：`.eq(条件, 字段, 值)`、`.like(条件, 字段, 值)` 的第一个参数是布尔，false 就不拼这个条件，实现「可选筛选」。
- **事务**：`ProjectService.createWithFirstTask()` 上标 `@Transactional(rollbackFor = Exception.class)`，项目插入 + 任务插入在同事务里，任一失败整段回滚。
- **测试**：16 个测试（MockMvc 覆盖正常/参数错误/404/分页/筛选 + 事务提交/回滚）。用 `@ActiveProfiles("test")` 切到 H2，跑测试完全不需要 MySQL。事务回滚测试见 `TransactionRollbackTest`。

## 6. 常见问题

| 现象 | 原因 / 解决 |
|---|---|
| `Communications link failure` | MySQL 没启动，或密码不对；`sudo systemctl start mysql`，或改 `DB_PASSWORD` |
| `Access denied for user 'root'` | 密码和默认 `root` 不一致，用 `export DB_PASSWORD=` 覆盖 |
| 表不存在 `Table 'taskdb.project' doesn't exist` | 没执行 `init.sql`，回第 2 步 |
| `mvn: command not found` | 用 IDEA Maven 面板，或 `sudo apt install maven` |
| 端口占用 | 改 `application.yml` 的 `server.port`，`api-test.http` 里的地址同步改 |
| 测试能过但运行报驱动错 | 测试走 H2、运行走 MySQL；确认联网下载了 `mysql-connector-j` |
