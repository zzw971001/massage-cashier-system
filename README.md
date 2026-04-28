# 按摩院收银系统

技术栈：

- 后端：Java 8、Spring Boot 2.7、MyBatis-Plus、MySQL
- 收银前端：Vue 2、JavaScript、Element UI
- 移动端：uniapp、JavaScript

已实现的基础闭环：

- 服务项目、房间、技师、会员管理
- 收银开单、订单明细、取消订单、确认收款
- 现金、微信、支付宝、银行卡、会员余额支付
- 会员充值、余额扣费、累计消费统计
- 收款后自动释放技师，房间进入清洁中，清洁完成后可设为空闲
- 今日收款、今日订单、待收款、房间和技师状态统计

## 目录

```text
massage-cashier-system
├── backend-java      # Spring Boot + MyBatis-Plus 后端
├── frontend-vue2    # Vue2 收银管理端
├── uniapp-mobile    # uniapp 移动端
└── sql/init.sql     # MySQL 初始化脚本
```

## 启动后端

1. 在 MySQL 中执行 `sql/init.sql`。
2. 如数据库账号不是 `root / 123456`，设置环境变量 `DB_USERNAME`、`DB_PASSWORD`，或修改 `backend-java/src/main/resources/application.yml`。
3. 启动：

```bash
cd backend-java
mvn spring-boot:run
```

后端默认地址：`http://localhost:8087`

## 启动收银前端

```bash
cd frontend-vue2
npm install
npm run serve
```

前端默认地址：`http://localhost:8081`

## 启动 uniapp

使用 HBuilderX 打开 `uniapp-mobile` 目录运行。真机或小程序调试时，把 `uniapp-mobile/common/request.js` 中的 `BASE_URL` 改成电脑的局域网 IP，例如：

```js
const BASE_URL = 'http://192.168.1.8:8087/api'
```

## 主要接口

- `GET /api/dashboard/summary` 营业概览
- `GET /api/services/available` 可售项目
- `GET /api/rooms/available` 空闲房间
- `GET /api/technicians/available` 可接单技师
- `POST /api/orders` 开单
- `POST /api/orders/{id}/pay` 收款
- `POST /api/members/{id}/recharge` 会员充值

当前版本没有加入账号登录、交班、退款、优惠券和权限控制；这些属于正式门店上线前应补的模块。
