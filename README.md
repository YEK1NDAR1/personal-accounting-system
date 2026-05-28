# 个人记账系统

这是一个用于练习 Java 后端开发的个人记账系统，包含用户认证、分类管理、账单管理、收支统计和中文操作界面。

## 技术栈

- Java 17+
- Spring Boot 3
- MyBatis-Plus
- H2 / MySQL
- JWT
- BCrypt
- Swagger UI
- Docker / Docker Compose

## 本地快速启动

项目默认使用 H2 内存数据库，适合先跑起来练接口和 CRUD。

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run
```

如果已经安装 Maven：

```powershell
mvn spring-boot:run
```

访问地址：

```text
中文界面：http://localhost:8080/
接口文档：http://localhost:8080/swagger-ui.html
H2 控制台：http://localhost:8080/h2-console
```

默认测试账号：

```text
用户名：zhangsan
密码：123456
```

## H2 控制台

```text
JDBC URL: jdbc:h2:mem:account_book
User Name: sa
Password: 留空
```

## MySQL 启动

先执行：

```sql
src/main/resources/schema.sql
```

再启动 MySQL profile：

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## Docker 启动

先打包：

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -DskipTests package
```

再启动：

```powershell
docker compose up --build
```

## 当前认证方式

登录接口返回 JWT：

```text
Authorization: Bearer <token>
```

为了兼容练习阶段的 Postman 调试，后端也暂时支持：

```text
X-User-Id: 1
```

## 主要功能

- 用户注册、登录、退出登录、查看当前用户、修改密码。
- JWT 登录认证，Token 过期和失效校验。
- BCrypt 密码加密，兼容旧 SHA-256 测试数据。
- 分类新增、查询、修改、删除。
- 分类支持图标、颜色、排序、启用状态。
- 分类下有账单时删除会改为停用。
- 账单新增、查询、修改、删除、批量删除。
- 账单支持支付方式和标签。
- 账单分页、类型筛选、分类筛选、时间范围筛选、备注和标签搜索。
- 月度收入、支出、结余统计。
- 分类支出统计。
- 最近 7 天收支趋势。
- 中文 Web 操作界面。
- Swagger 接口文档。
- MockMvc 接口测试。
- Dockerfile 和 Docker Compose。

## 常用命令

```powershell
# 编译
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -DskipTests compile

# 测试
.\.tools\apache-maven-3.9.9\bin\mvn.cmd test

# 打包
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -DskipTests package

# 停止后台服务
Stop-Process -Id (Get-Content target/app.pid)
```
