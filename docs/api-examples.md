# 接口调用示例

## 1. 登录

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

返回结果中的 `token` 用于后续接口：

```text
Authorization: Bearer <token>
```

## 2. 新增分类

```http
POST http://localhost:8080/categories
Content-Type: application/json
Authorization: Bearer <token>
```

```json
{
  "name": "健身",
  "type": "expense",
  "icon": "tag",
  "color": "#2563eb",
  "sortOrder": 4
}
```

## 3. 查询分类

```http
GET http://localhost:8080/categories?type=expense
Authorization: Bearer <token>
```

## 4. 新增账单

```http
POST http://localhost:8080/bills
Content-Type: application/json
Authorization: Bearer <token>
```

```json
{
  "categoryId": 2,
  "amount": 25.50,
  "type": "expense",
  "paymentMethod": "wechat",
  "tags": "工作日,午餐",
  "remark": "午饭",
  "billTime": "2026-05-28T12:30:00"
}
```

## 5. 分页查询账单

```http
GET http://localhost:8080/bills?pageNum=1&pageSize=10&type=expense&paymentMethod=wechat&tags=午餐
Authorization: Bearer <token>
```

## 6. 批量删除账单

```http
DELETE http://localhost:8080/bills
Content-Type: application/json
Authorization: Bearer <token>
```

```json
{
  "ids": [1, 2]
}
```

## 7. 月度统计

```http
GET http://localhost:8080/statistics/monthly?year=2026&month=5
Authorization: Bearer <token>
```

## 8. 分类支出统计

```http
GET http://localhost:8080/statistics/category?year=2026&month=5
Authorization: Bearer <token>
```

## 9. 最近趋势

```http
GET http://localhost:8080/statistics/trend?days=7
Authorization: Bearer <token>
```
