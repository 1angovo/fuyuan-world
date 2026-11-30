# 福元的世界 - 宠物档案与成长健康管理平台

这是一个基于 Spring Boot 和原生 HTML/CSS/JavaScript 开发的全栈项目，用于维护宠物档案、成长记录、健康记录和照护提醒，并通过统计看板展示数据库中的业务数据。

## 技术栈

- 前端：HTML5、CSS3、原生 JavaScript、ECharts 5
- 后端：Java 17、Spring Boot 3.2.5
- 持久层：MyBatis 3.0.3
- 数据库：H2（本地开发）、MySQL 5.7+（部署）
- 构建与测试：Maven、JUnit 5、Spring Boot Test

## 一期功能模块

1. 宠物档案：档案查询、新增、编辑和删除。
2. 成长日记：日记维护、分类、日期查询和分页展示。
3. 照片相册：照片上传、分类筛选、展示和删除。
4. 留言管理：访客提交、管理员审核、拒绝和删除，公开页面只显示已通过留言。
5. 朋友管理：朋友档案及关联照片维护。
6. 健康记录：疫苗、体检、驱虫等记录及费用维护。
7. 照护提醒：提醒建档、编辑、查询、完成和删除。
8. 统计分析：日记趋势折线图、健康费用分类柱状图、留言状态占比饼图和照护提醒明细表，支持日期范围筛选和同步刷新。

## 角色与测试账号

| 账号 | 密码 | 角色 | 权限范围 |
|------|------|------|----------|
| admin | 123456 | ADMIN | 全部业务功能及留言审核 |
| operator | 123456 | OPERATOR | 档案、日记、照片、朋友、健康记录、照护提醒和统计，不可审核留言 |

以上账号仅用于课程演示和测试。管理接口使用 Bearer Token 鉴权，Token 有效期为8小时；服务重启后需要重新登录。

## 本地启动

```powershell
.\mvnw.cmd spring-boot:run
```

或打包后运行：

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target/Fuyuan-0.0.1-SNAPSHOT.jar
```

访问地址：

- 用户页面：http://localhost:8080
- 管理后台：http://localhost:8080/admin.html
- 健康与提醒：http://localhost:8080/care.html
- 统计看板：http://localhost:8080/stats.html

默认使用 H2 文件数据库 `./data/fuyuan_db`。健康记录和照护提醒中包含明确标注为“演示数据”的初始化记录，正式使用前应替换为真实、可核验的数据。

## 运行测试

```powershell
.\mvnw.cmd test
```

测试覆盖应用启动、双角色登录、Token 鉴权、操作员权限边界及新增业务功能。

## MySQL部署

部署工程包含 Dockerfile 和 render.yaml。MySQL 环境需要配置：

- `SPRING_PROFILES_ACTIVE=mysql`
- `MYSQL_ADDRESS=数据库地址:端口`
- `MYSQL_USERNAME=数据库账号`
- `MYSQL_PASSWORD=数据库密码`
- `UPLOAD_PATH=持久化上传目录`

数据库脚本位于项目上级目录的 `schema-manual.sql`，包含角色字段迁移、测试账号和一期数据表。不要把真实数据库密码提交到代码仓库。

## 工程结构

```text
Fuyuan
├── src/main/java/com/example/fuyuan
│   ├── common          # 统一响应结构
│   ├── config          # Web、跨域、鉴权和数据库迁移配置
│   ├── controller      # REST API
│   ├── entity          # 数据库实体
│   ├── mapper          # MyBatis Mapper
│   └── service         # 业务逻辑
├── src/main/resources
│   ├── static          # 前台、后台和统计页面
│   ├── application.properties
│   ├── application-h2.properties
│   ├── application-mysql.properties
│   └── schema.sql
└── src/test            # 自动化测试
```

原 GitHub Pages 地址仅用于前端静态预览，不能作为本全栈系统的公有云部署凭证。
