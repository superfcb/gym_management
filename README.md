# 健身房信息管理系统

《数据库系统原理》课程设计项目还原版（已做 UI 与功能升级）。系统面向健身房管理员与普通会员，提供会员管理、课程管理、课程预约、器材管理、运营概览等功能，采用 **Java Swing + FlatLaf + JDBC + MySQL** 实现，整体结构为 **UI 层 → Service 层 → DAO 层 → 数据库层**，与课程设计报告中的系统架构一致。

## 零、项目内便携环境（已下载）

本项目已经把运行所需环境放在 `tools/` 目录中，**不用另外安装 JDK、MySQL、Maven**：

| 组件 | 版本 | 路径 |
| --- | --- | --- |
| JDK | OpenJDK 17.0.2 | `tools/jdk-17` |
| MySQL | 8.0.29（Windows x64 便携版） | `tools/mysql-8.0.29-winx64` |
| Maven | 3.9.9 | `tools/apache-maven-3.9.9` |
| JDBC 驱动 | mysql-connector-j 8.0.33 | `lib/mysql-connector-j-8.0.33.jar` |
| MySQL 数据目录 | 已初始化 | `tools/mysql-data` |

MySQL 监听 `3306` 端口，root 密码为 `123456`，数据库名 `gym_db`。

常用脚本：

| 脚本 | 作用 |
| --- | --- |
| `tools/start-mysql.bat` | 启动 MySQL（已在运行时直接跳过） |
| `tools/stop-mysql.bat` | 停止 MySQL |
| `tools/mysql-console.bat` | 打开 `gym_db` 的命令行 |
| `tools/reset-db.bat` | 重新导入 `sql/gym_db.sql`（会清空数据） |
| `tools/demo-data.bat` | 导入可选演示数据 `sql/demo_data.sql`（预约记录） |
| `run.bat` | 自动设置环境 → 启动 MySQL → Maven 构建 → 启动程序 |

直接双击 `run.bat` 即可运行。`run.bat` 使用 `tools/m2-repository` 作为 Maven 本地仓库，不会污染系统目录。

### 无控制台黑框启动（推荐日常使用）

构建完成后，日常使用请双击：

```text
E:\gym\GymManagement.lnk
```

这个快捷方式会用隐藏的 PowerShell 启动 MySQL（若未启动），再用 `javaw.exe` 打开程序，不会出现命令行黑框。它直接使用 `target` 中已构建好的 jar，因此修改代码后需要先运行一次 `run.bat` 重新构建，再继续使用该快捷方式。

## 升级亮点

本次升级在保持原有数据库结构、业务规则和报告功能的基础上，重点提升了界面观感与使用体验：

- **现代 UI**：引入 FlatLaf 3.4.1 主题，统一圆角、字体、配色、表格与对话框风格；
- **侧边栏导航**：管理员端与会员端均改为深色侧边栏 + 卡片式内容区；
- **管理员概览页**：会员数、课程数、器材数、有效预约 4 个统计卡片，课程报名进度条，最近预约列表；
- **会员课程卡片**：课程以卡片展示名称、时间、简介、已报名/容量、进度条、剩余名额；满员自动禁用报名按钮；
- **页面拆分**：会员端拆分为“课程中心 / 我的课程 / 个人信息”，操作路径更清晰；
- **表格增强**：斑马纹、行高、可点击表头排序、状态胶囊标签（可报名 / 已满 / 可用 / 维修中 / 报废 / 已报名 / 已取消）；
- **搜索与筛选**：课程、器材、会员、预约均支持搜索；预约还可按“已报名 / 已取消”筛选；
- **CSV 导出**：管理员四个管理页面均支持把当前表格导出为 CSV（UTF-8 BOM，Excel 直接打开）；
- **更完善的数据校验**：手机号、邮箱格式校验；编辑会员时不再回显明文密码，留空表示不修改；
- **更友好的空状态**：暂无预约、暂无课程、搜索无结果等场景都有明确提示；
- **窗口自适应**：按屏幕可用区域自动调整窗口大小并居中，避免小屏幕下超出显示范围。
- **统一图标**：快捷方式、程序窗口、任务栏和 Alt+Tab 都使用同一个健身哑铃图标。

## 一、功能概览

### 管理员端

- 管理员登录（账号、密码校验，错误提示）
- 概览：会员总数、课程总数、器材总数、有效预约、课程报名进度、最近预约
- 会员管理：新增、修改、删除、按用户名/姓名/手机号查询
- 课程管理：新增、修改、删除、按课程名/描述/时间查询，设置课程容量
- 器材管理：新增、修改、删除、查询，维护器材状态（可用 / 维修中 / 报废）
- 预约管理：查看全部预约记录，删除异常或失效预约
- CSV 导出：课程、器材、会员、预约表格均支持导出当前显示内容

### 会员端

- 会员登录、会员自助注册
- 课程中心：卡片式浏览可报名课程，搜索课程名称/描述/时间
- 课程报名：自动校验课程是否存在、是否已满、是否重复报名
- 我的课程：查看已报名课程、退选课程
- 个人信息：查看资料、修改姓名/手机号/邮箱、修改密码

### 数据库特性

- 5 张核心表：`admin`、`member`、`course`、`equipment`、`enrollments`
- 主键、自增、唯一索引、普通索引、外键约束
- 视图 `member_enroll_view`
- 触发器 `trg_enrollment_check`：数据库层兜底校验课程容量与重复报名
- 触发器 `trg_course_capacity_update`：阻止把课程容量调到低于当前已报名人数
- 事务控制：报名时锁定课程行（`SELECT ... FOR UPDATE`），防止并发超卖

## 二、技术栈

| 层次 | 技术 |
| --- | --- |
| 界面层 | Java Swing + FlatLaf 3.4.1 现代主题 |
| 业务层 | Java 8，Service 类 |
| 数据访问层 | JDBC（PreparedStatement） |
| 数据库 | MySQL 8.0（兼容 5.7） |
| 构建工具 | Maven 3.6+ |

## 三、目录结构

```
gym/
├── pom.xml                          Maven 配置（mysql-connector-j）
├── run.bat                          Windows 一键编译运行脚本
├── GymManagement.lnk                隐藏控制台启动快捷方式（日常使用）
├── README.md                        本文件
├── lib/
│   └── mysql-connector-j-8.0.33.jar  JDBC 驱动（javac 备用）
├── assets/
│   ├── gym-fit.ico                   健身哑铃图标（快捷方式图标）
│   └── gym-fit.png                   图标的 PNG 版本
├── tools/
│   ├── jdk-17/                      便携版 OpenJDK 17
│   ├── mysql-8.0.29-winx64/         便携版 MySQL
│   ├── mysql-data/                  MySQL 数据目录（已初始化）
│   ├── apache-maven-3.9.9/          便携版 Maven（含华为云镜像配置）
│   ├── m2-repository/               Maven 本地仓库
│   ├── *.bat                        启动/停止/重置 MySQL 等脚本
│   └── launch-hidden.ps1            隐藏控制台启动脚本（快捷方式调用）
├── sql/
│   ├── gym_db.sql                   建库、建表、视图、触发器、初始数据
│   └── demo_data.sql                可选演示数据（5 条预约记录）
├── docs/
│   ├── 数据库设计说明.md             概念/逻辑/物理设计与完整性约束
│   ├── 功能与界面说明.md             各界面与报告模块的对应关系
│   ├── 测试用例.md                   功能、边界、异常测试用例
│   └── screenshots/                 升级后的界面截图
└── src/main/
    ├── java/com/gym/
    │   ├── Main.java                程序入口
    │   ├── entity/                  实体类（Admin、Member、Course、Equipment…）
    │   ├── dao/                     数据访问层
    │   ├── service/                 业务逻辑层、登录会话、业务异常
    │   ├── ui/                      Swing 界面（登录、管理员、会员）
    │   │   ├── panel/               各功能面板
    │   │   ├── components/          圆角卡片、统计卡、课程卡、状态标签等
    │   │   └── dialog/              新增/修改/注册对话框
    │   └── util/                    数据库工具、字符串工具、CSV 导出
    └── resources/
        ├── db.properties            数据库连接配置
        └── com/gym/ui/gym-fit.png   窗口 / 任务栏图标
```

## 四、快速开始

### 1. 环境准备

**本机已自带环境，直接跳到“4. 编译运行”双击 `run.bat` 即可。** 下面的安装步骤适用于把项目拷到另一台电脑、且没有拷贝 `tools/` 目录的情况：

- JDK 8 或更高版本（需包含 `javac`）
- MySQL 8.0（或 5.7）
- Maven 3.6+（也可以直接用 IntelliJ IDEA / Eclipse 导入 Maven 项目）

### 2. 初始化数据库

方式一：命令行（在项目根目录执行）

```bash
mysql -u root -p < sql/gym_db.sql
```

方式二：用 Navicat / DataGrip / MySQL Workbench 打开 `sql/gym_db.sql` 并整体执行。

脚本会自动创建 `gym_db` 数据库、5 张表、视图、触发器，并写入初始管理员、会员、课程、器材数据。

### 3. 修改数据库连接

编辑 `src/main/resources/db.properties`，改成你本机的 MySQL 账号密码：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/gym_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=123456
```

### 4. 编译运行

方式一：Maven 命令行

```bash
mvn clean package
java -jar target/gym-management-system-jar-with-dependencies.jar
```

方式二：Windows 双击 `run.bat`（自动使用 `tools/` 中的 JDK、Maven，并在需要时启动 MySQL，不需要配置 PATH）。

方式三：IDE 中运行 `com.gym.Main` 的 `main` 方法。

### 5. 可选演示数据

默认初始化脚本的预约表为空。如果想立即看到概览页、我的课程、预约管理有内容，可运行：

```bat
tools\demo-data.bat
```

等价于执行 `sql/demo_data.sql`，会为 5 位会员各插入一条课程预约（fan / 有氧舞蹈班、陈某 / 瑜伽基础班等）。该脚本可重复执行，不会重复插入。

## 五、本机验证情况

本项目已在本机完成实际验证：

1. `mvn clean package` 构建成功，生成 `target/gym-management-system-jar-with-dependencies.jar`；
2. MySQL 8.0.29 成功导入 `sql/gym_db.sql`：1 个管理员、6 个会员、8 门课程、8 件器材，视图和 2 个触发器创建成功；
3. 数据库触发器验证通过：重复报名被拒绝、课程满员被拒绝、容量下调到低于已报名人数被拒绝；
4. 服务层测试通过：管理员/会员登录、注册、报名、重复报名拦截、容量下调保护、手机号校验、退选、删除会员；
5. 登录界面自动化测试通过：输入 `admin1/123456` 后成功打开管理员主界面；
6. 管理员概览、课程/器材/会员/预约管理、会员课程中心/我的课程/个人信息页面均已实际渲染检查；
7. CSV 导出工具通过测试（含逗号、引号转义与 UTF-8 BOM）。

## 界面截图

> 截图使用 `sql/demo_data.sql` 的演示数据生成，实际初始数据预约表为空。

**登录界面**

![登录界面](docs/screenshots/login.png)

**管理员概览**

![管理员概览](docs/screenshots/admin-dashboard.png)

**管理员课程管理**

![课程管理](docs/screenshots/admin-courses.png)

**管理员器材管理**

![器材管理](docs/screenshots/admin-equipment.png)

**管理员会员管理**

![会员管理](docs/screenshots/admin-members.png)

**管理员预约管理**

![预约管理](docs/screenshots/admin-enrollments.png)

**会员课程中心**

![会员课程中心](docs/screenshots/member-courses.png)

**会员我的课程**

![我的课程](docs/screenshots/member-mine.png)

**会员个人信息**

![个人信息](docs/screenshots/member-profile.png)

## 六、默认账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin1` | `123456` |
| 会员 | `chen` | `123456` |
| 会员 | `fan` | `123456` |
| 会员 | `gao` | `123456` |
| 会员 | `guan` | `123456` |
| 会员 | `dong` | `123456` |
| 会员 | `guo` | `123456` |

会员也可以在登录页点击“没有账号？注册新会员”自助注册。

## 七、界面说明

1. **登录界面**：左侧品牌展示区（渐变背景、系统名称与功能说明），右侧登录表单，通过“管理员登录 / 会员登录”分段按钮切换身份；密码支持显示/隐藏，会员可自助注册。
2. **管理员主界面**：深色侧边栏导航（概览、课程管理、器材管理、会员管理、预约管理），顶部显示当前页面标题和说明，底部显示管理员头像、账号与退出登录。
3. **概览**：4 个统计卡片 + 课程报名进度列表 + 最近预约列表，可手动刷新数据。
4. **课程管理**：搜索框、课程列表（已报名 / 上限 / 状态）、新增/修改/删除/导出 CSV/刷新。
5. **器材管理**：搜索、状态标签、增删改查与 CSV 导出。
6. **会员管理**：搜索、会员增删改查与 CSV 导出；修改会员时密码留空表示不修改。
7. **预约管理**：按会员/课程搜索、按状态筛选、删除预约、CSV 导出。
8. **会员端**：侧边栏导航“课程中心 / 我的课程 / 个人信息”。课程中心以卡片展示课程名称、时间、简介、报名进度、剩余名额和报名按钮；满员自动禁用。

## 八、数据库设计摘要

详细说明见 [`docs/数据库设计说明.md`](docs/数据库设计说明.md)。

| 表 | 主键 | 外键 | 主要字段 |
| --- | --- | --- | --- |
| `admin` | `id` | — | `username`（唯一）、`password` |
| `member` | `id` | — | `username`（唯一）、`password`、`name`、`phone`、`email` |
| `course` | `id` | — | `name`、`description`、`schedule`、`capacity` |
| `equipment` | `id` | — | `name`、`type`、`purchase_date`、`status` |
| `enrollments` | `id` | `course_id → course.id`、`member_id → member.id` | `enroll_date`、`status` |

预约关系的本质是会员与课程之间的多对多联系，通过 `enrollments` 中间表拆解，满足 2NF/3NF，避免数据冗余。

## 九、关键业务规则

- 同一会员同一课程只能存在一条“已报名”记录；已报名的课程会从“可报名课程”列表中移除；
- 报名人数（`status = '已报名'` 的记录数）不能超过课程 `capacity`；
- 课程/会员存在“已报名”记录时不能直接删除，需先在预约管理中处理；只剩“已取消”历史记录时，删除会自动清理这些历史记录；
- 取消预约将记录状态改为“已取消”，释放名额，可再次报名；
- 管理员可在“预约管理”中删除任意预约记录。

## 十、测试

报告中的测试场景均已覆盖，详见 [`docs/测试用例.md`](docs/测试用例.md)：

- 正确账号密码登录成功；错误密码提示失败；
- 新会员注册后数据库新增一条记录；
- 预约未满课程成功；已满课程提示失败；重复预约提示失败；
- 修改器材状态成功；
- 管理员对会员、课程、器材的增删改查；
- 空字段、负数容量、非法器材状态等边界校验；
- 新增：手机号/邮箱格式校验、编辑会员密码留空不修改、课程已报名人数与剩余名额展示、CSV 导出、预约状态筛选。

## 十一、常见问题

**1. 启动后提示“数据库访问失败”或连接超时**

- 确认 MySQL 服务已启动（`net start mysql` 或服务管理器）；
- 确认已执行 `sql/gym_db.sql`；
- 检查 `db.properties` 中的端口、库名、用户名、密码；
- MySQL 8 的 `caching_sha2_password` 认证需要驱动 8.x，本项目已使用 `mysql-connector-j 8.0.33`。

**2. 中文乱码**

- 数据库和表使用 `utf8mb4`；
- JDBC URL 保留 `useUnicode=true&characterEncoding=UTF-8`；
- 用支持 UTF-8 的编辑器保存 `db.properties` 和 `.sql` 文件。

**3. Maven 下载依赖慢**

可在 `~/.m2/settings.xml` 配置阿里云镜像，或在 IDE 中配置 Maven 镜像后重新导入。

**4. 触发器创建失败**

`sql/gym_db.sql` 使用了 `DELIMITER`，请用 MySQL 命令行或支持 DELIMITER 的客户端整体执行；如果在某些图形化工具中报错，可先执行建表部分，再单独执行触发器段落。

## 十二、说明

- 本项目是课程设计还原版，密码按报告示例以明文保存，便于演示与测试；实际生产系统应使用 BCrypt 等算法加盐哈希存储。
- 界面字体优先使用“微软雅黑”，在无该字体的系统上会自动回退到默认字体。
- 项目结构与报告中的 UI → Service → DAO → DB 分层一致；数据访问使用 JDBC，未引入额外框架，方便课程答辩时讲清每一层职责。
