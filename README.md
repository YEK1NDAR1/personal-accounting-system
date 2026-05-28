# 个人记账系统后端

这是一个适合 Java 后端入门练习的 Spring Boot CRUD 项目，包含用户、分类、账单和简单统计模块。

## 技术栈

- Java 17+
- Spring Boot 3
- MyBatis-Plus
- MySQL
- Spring Validation
- Swagger UI

## 启动步骤

默认使用 H2 内存数据库，适合先把项目跑起来练接口，不需要提前安装或配置数据库。

1. 启动项目：

```bash
.tools/apache-maven-3.9.9/bin/mvn spring-boot:run
```

如果你已经把 Maven 配到了环境变量，也可以直接：

```bash
mvn spring-boot:run
```

2. 打开接口文档：

```text
http://localhost:8080/swagger-ui.html
```

当前如果已经由 Codex 后台启动，可以直接访问上面的地址。停止后台服务：

```powershell
Stop-Process -Id (Get-Content target/app.pid)
```

3. 打开 H2 控制台：

```text
http://localhost:8080/h2-console
```

H2 登录信息：

```text
JDBC URL: jdbc:h2:mem:account_book
User Name: sa
Password: 留空
```

## 切换到 MySQL

如果要使用 MySQL，先执行 `src/main/resources/schema.sql` 创建库表，然后修改 `src/main/resources/application-mysql.yml` 里的账号密码，再用 MySQL profile 启动：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## 当前登录约定

第一版暂时不接 JWT。登录成功后会返回 `userId`，调用分类、账单、统计等接口时，在请求头携带：

```text
X-User-Id: 1
```

## 主要接口

```text
POST   /users/register
POST   /users/login
GET    /users/me
PUT    /users/password

POST   /categories
GET    /categories
PUT    /categories/{id}
DELETE /categories/{id}

POST   /bills
GET    /bills
GET    /bills/{id}
PUT    /bills/{id}
DELETE /bills/{id}

GET    /statistics/monthly
GET    /statistics/category
```
