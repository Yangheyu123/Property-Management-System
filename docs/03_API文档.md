# API 文档

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 登录

```http
POST /api/v1/auth/login
```

请求体：

```json
{
  "username": "admin",
  "password": "admin123"
}
```

## 通用 CRUD

以下资源均支持列表、新增、修改、删除：

| 资源 | 路径 |
| --- | --- |
| 用户 | `/api/v1/users` |
| 角色 | `/api/v1/roles` |
| 小区 | `/api/v1/communities` |
| 楼栋 | `/api/v1/buildings` |
| 房屋 | `/api/v1/houses` |
| 业主 | `/api/v1/owners` |
| 业主房屋关联 | `/api/v1/owner-houses` |
| 报修 | `/api/v1/repairs` |
| 投诉 | `/api/v1/complaints` |
| 费用项目 | `/api/v1/fee-items` |
| 账单 | `/api/v1/bills` |
| 缴费记录 | `/api/v1/payments` |

列表查询示例：

```http
GET /api/v1/repairs?page=1&size=10&keyword=水电&status=PENDING
```

## 业务接口

```http
PUT /api/v1/repairs/{id}/status
PUT /api/v1/complaints/{id}/reply
PUT /api/v1/bills/{id}/pay
GET /api/v1/dashboard
```

请求需携带 Header：

```text
Authorization: Bearer <token>
```
