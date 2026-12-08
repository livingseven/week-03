# Week-03 团队 Git 流程（feature 分支 → PR → 合并 → 标签）

这周开始正式用团队仓库。**核心规则：不许直接往 main 推代码，所有人从自己的 feature 分支开 PR，审过才合并。**

## 前置

团队仓库已建好（沿用组内约定的地址，例：`https://github.com/livingseven/团队仓库.git`），main 是基线。每人已把 Week-02 的脚手架合进来。

## 第一步：建个人功能分支（Linux 终端）

进项目目录后：

```bash
git checkout main          # 先回到 main
git pull origin main       # 拉最新的团队代码，避免基于旧版本开发

git checkout -b feature/你的名字    # 例：feature/liyongqi
git branch                 # 确认当前在 feature/* 上（前面有 *）
```

> 分支名用 `feature/` 开头，后面写你的名字或功能，如 `feature/task-page`、`feature/liyongqi`。

## 第二步：开发并提交

在这个分支上完成你负责的部分（建表 SQL、CRUD、分页、事务等），然后：

```bash
git add .
git commit -m "feat: 完成建表与CRUD"
git commit -m "feat: 加分页和条件查询"
git commit -m "test: 补事务回滚测试"
git push -u origin feature/你的名字
```

> 提交信息写清楚做了什么，组员看 PR 时一眼就懂。

## 第三步：开 Pull Request（网页）

1. 浏览器打开团队仓库 → 顶部 **`Pull requests`** → **`New pull request`**
2. compare 选你的分支 `feature/你的名字`，base 选 `main`
3. 填标题和说明（做了什么、怎么测的），点 **`Create pull request`**
4. 在 PR 页面右侧 **Reviewers** 里选一位组员当审查人

**提交 PR 后 CI 会自动跑** `.github/workflows/ci.yml`（跑 16 个测试）。等它变绿再请人审。

## 第四步：组员审查与合并

审查人做的事：

1. 打开 PR → **`Files changed`** 逐个看改动
2. 有问题就在对应行点一下留评论，作者改完再 push，PR 自动更新
3. 没问题点 **`Review`** → **`Approve`**
4. 回到 PR 点 **`Merge pull request`** → **`Confirm merge`**

合并后你的改动就进 main 了。删掉远程分支（GitHub 合并页有按钮），本地也清一下：

```bash
git checkout main
git pull origin main
git branch -d feature/你的名字
```

## 第五步：打 week-03 标签（全员合并完成后）

由一个人执行，在 main 上打：

```bash
git checkout main
git pull origin main
git tag week-03
git push origin week-03
git ls-remote --tags origin    # 验证远端能看到 week-03
```

网页验证：仓库首页 → 分支下拉切到 **Tags** → 能看到 `week-03`。

## 常见坑（提前避开）

| 现象 | 原因 / 解决 |
|---|---|
| push 时问用户名密码 | 密码填 **Personal Access Token（PAT）**，不是登录密码；要勾 `repo` + `workflow`（否则推 ci.yml 被拒） |
| 推 ci.yml 报 `workflow scope` | PAT 少勾 `workflow`，重新生成勾上；或先在网页建 ci.yml |
| 目录名有单引号 `LivingSeven'work` | `cd` 时用双引号包整段：`cd ~/"LivingSeven'work/..."` |
| PR 里 CI 一直红 | 看 Actions 日志；大多是测试没过或依赖没下载完 |
| 合并后本地还是旧代码 | 忘了 `git pull origin main`，回到 main 拉一下 |
| `non-fast-forward` | 你的分支落后于 main，`git pull origin main` 合并后再 push |

## 这周要留的证据截图

- 分支列表（`feature/*` 存在）
- PR 页面（改动 + CI 绿勾 + Approve）
- 合并后的 main commit 记录
- Tags 页的 `week-03`
