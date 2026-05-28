# 接口调用示例

## 1. 注册

```http
POST http://localhost:8080/users/register
Content-Type: application/json
```

```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三"
}
```

## 2. 登录

```http
POST http://localhost:8080/users/login
Content-Type: application/json
```

```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

登录成功后记住返回的 `userId`，后续接口都带请求头：

```text
X-User-Id: 1
```

## 3. 新增分类

```http
POST http://localhost:8080/categories
Content-Type: application/json
X-User-Id: 1
```

```json
{
  "name": "餐饮",
  "type": "expense"
}
```

## 4. 查询分类

```http
GET http://localhost:8080/categories?type=expense
X-User-Id: 1
```

## 5. 新增账单

```http
POST http://localhost:8080/bills
Content-Type: application/json
X-User-Id: 1
```

```json
{
  "categoryId": 1,
  "amount": 25.50,
  "type": "expense",
  "remark": "午饭",
  "billTime": "2026-05-28T12:30:00"
}
```

## 6. 分页查询账单

```http
GET http://localhost:8080/bills?pageNum=1&pageSize=10&type=expense&keyword=午饭
X-User-Id: 1
```

带时间范围时，空格需要 URL 编码为 `%20`：

```http
GET http://localhost:8080/bills?startTime=2026-05-01%2000:00:00&endTime=2026-05-31%2023:59:59
X-User-Id: 1
```

## 7. 月度统计

```http
GET http://localhost:8080/statistics/monthly?year=2026&month=5
X-User-Id: 1
```

## 8. 分类支出统计

```http
GET http://localhost:8080/statistics/category?year=2026&month=5
X-User-Id: 1
```
