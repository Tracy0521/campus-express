# 校园快递收发系统 - 后端 API 说明

## 技术栈
- Java 17 + Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA + MySQL
- Maven

## 数据库准备

1. 安装并启动 MySQL（8.0+）
2. 执行初始化脚本：
   ```bash
   mysql -u root -p < sql/init.sql
   ```
3. 修改 `src/main/resources/application.yml` 中的数据库账号密码：
   ```yaml
   spring:
     datasource:
       username: root
       password: 你的密码
   ```

首次启动时 JPA 会自动建表，并插入测试账号和快递公司数据。

## 启动
```bash
mvn spring-boot:run
```
服务地址：`http://localhost:8081`

## 测试账号
| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | 13800000000 | admin123 |
| 学生 | 13800000001 | 123456 |
| 教职工 | 13800000002 | 123456 |

验证码（开发环境）：`123456`

## 模块与接口

### 1. 用户注册登录 `/api/auth`
- `POST /register` 注册
- `POST /login` 登录（支持 password / sms）
- `POST /forgot-password` 找回密码
- `GET /sms-code?phone=` 获取验证码
- `GET /me` 当前用户信息
- `PUT /profile` 更新个人信息
- `POST /logout` 退出

### 2. 用户管理 `/api/users`（管理员）
- `GET /search?phone=` 按手机号查姓名（入库自动联想）
- `GET /` 用户列表
- `PUT /{id}` 更新用户
- `DELETE /{id}` 删除用户
- `GET /stats` 用户统计

### 3. 快递入库 `/api/inbound`（管理员）
- `POST /` 单条入库
- `POST /batch` 批量 JSON 入库
- `POST /import` Excel 批量导入
- `GET /records` 入库记录查询

### 4. 取件核验 `/api/pickup`（管理员）
- `GET /preview?pickupCode=` 或 `?phone=` 包裹预览
- `POST /verify` 确认核验并出库
- `GET /logs/today` 今日核验流水
- `GET /stats/today` 今日核验统计

### 5. 在线寄件 `/api/mailing`
- `GET /couriers` 快递公司列表
- `POST /estimate` 运费估算
- `POST /orders` 创建寄件订单
- `GET /orders` 我的订单
- `POST /orders/{id}/pay` 支付
- `POST /orders/{id}/cancel` 取消
- `GET/POST/DELETE /addresses` 地址簿
- `GET/POST/DELETE /templates` 寄件模板

### 6. 物流查询 `/api/logistics`
- `GET /{trackingNumber}` 按快递单号查询
- `POST /query` 多条件查询
- `GET /my` 我的快递

## 请求头
除公开接口外，需携带：
```
Authorization: Bearer <token>
```

## Excel 导入格式（第一行为表头）
| 快递单号 | 快递公司 | 手机号 | 收件人 | 区域 | 货架 | 层级 |
|---------|---------|--------|--------|------|------|------|
