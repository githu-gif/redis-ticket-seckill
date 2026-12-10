# Redis Ticket Seckill — 演出抢票系统

一个基于 **Redis** 的高并发演出抢票系统演示项目，完整实现了「演出 — 票档 — 订单」的抢票业务闭环，
重点解决秒杀场景下的**超卖、重复下单、库存一致性、接口吞吐量**等典型问题。

## 核心亮点

### 抢票秒杀链路

```
用户请求 ──> Lua 脚本原子判断 ──> Redis Stream ──> 异步消费线程 ──> MySQL 落库
            │ 库存充足？           │ xAdd 订单消息     │ Redisson 锁防一人重复下单
            │ 一人一档？           └─ 秒杀接口毫秒返回  │ DB 库存条件扣减兜底
            │ 抢票时间窗口？                            └─ 生成订单
            └─ 扣减库存 + 记录购买用户（一次网络往返完成）
```

- **Lua 原子秒杀**（`seckill.lua`）：时间校验、库存判断、一人一档、扣减库存、投递 Stream 消息全部在一个脚本内原子完成，返回码区分「售罄 / 重复购买 / 未开始 / 已结束 / 未初始化」等 6 种情况。
- **Redis Stream 异步下单**：秒杀接口只做资格判断与消息投递，订单创建由后台单线程消费组完成，处理失败自动重读 Pending List，保证消息不丢。
- **Redisson 分布式锁**：消费订单时按用户加锁，防止并发重复下单；一人一档在 DB 层再兜底校验一次。
- **库存预热**：应用启动时（`TicketStockInitializer`）用 `setIfAbsent` 将可售票档库存与抢票时间窗口预热到 Redis，且不会覆盖已扣减的实时库存。
- **订单取消与回滚**（`cancel.lua`）：取消订单时 Lua 脚本原子回滚 Redis 库存并移除一人一档标记，数据库库存同步回滚。
- **订单状态机**：待支付(1) → 已支付(2) / 已取消(4)，支付与取消均使用条件更新防止并发篡改。
- **缓存与查询**：演出详情走 Redis 缓存（`CacheClient` 封装空值缓存防穿透），票档列表实时返回 Redis 库存；订单 ID 由 `RedisIdWorker`（时间戳 + Redis 自增）生成。
- **登录态**：手机验证码登录，Token 存 Redis Hash，拦截器自动刷新有效期，`UserHolder` ThreadLocal 透传用户。

## 技术栈

- Java 8 / Spring Boot 2.3.12
- MyBatis-Plus 3.4.3 + MySQL 8
- Redis（Lettuce 6.1.6）+ Redisson 3.13.6
- Hutool 5.7.17 / Lombok

## 快速开始

### 1. 环境准备

- JDK 1.8、Maven 3.6+
- MySQL 8（默认 `127.0.0.1:3306`，数据库名 `ticket_seckill`，可自行修改）
- Redis（默认 `127.0.0.1:6379`）

### 2. 初始化数据库

执行 [`src/main/resources/db/init.sql`](src/main/resources/db/init.sql)，
包含用户（tb_user）、演出（tb_show）、票档（tb_ticket）、订单（tb_ticket_order）四张表的建表语句与示例数据。

### 3. 修改配置（可选）

数据库与 Redis 连接参数支持通过环境变量覆盖，不设置时使用默认本地开发值：

```bash
export DB_URL="jdbc:mysql://127.0.0.1:3306/ticket_seckill?useSSL=false&serverTimezone=Asia/Shanghai"
export DB_USERNAME=root
export DB_PASSWORD=123456
export REDIS_HOST=127.0.0.1
export REDIS_PORT=6379
```

### 4. 启动

```bash
mvn spring-boot:run
# 或
mvn clean package -DskipTests
java -jar target/redis-ticket-seckill-0.0.1-SNAPSHOT.jar
```

服务默认运行在 `http://localhost:8081`。

## 主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/user/code` | 发送短信验证码 |
| POST | `/user/login` | 验证码登录，返回 Token |
| GET | `/show/list` | 演出列表（分页） |
| GET | `/show/categories` | 演出分类 |
| GET | `/show/{id}` | 演出详情（Redis 缓存） |
| GET | `/show/{id}/tickets` | 某演出的票档列表（实时 Redis 库存） |
| GET | `/ticket/{id}` | 票档详情 |
| POST | `/ticket` | 新增票档（同步初始化 Redis 库存与时间窗口） |
| POST | `/ticket-order/seckill/{ticketId}` | **抢票**（Lua 原子判断 + 异步下单） |
| GET | `/ticket-order/{orderId}` | 查询订单（秒杀成功后轮询获取创建结果） |
| GET | `/ticket-order/my` | 我的订单列表 |
| POST | `/ticket-order/pay/{orderId}` | 支付订单 |
| POST | `/ticket-order/cancel/{orderId}` | 取消订单（回滚库存） |

除标注外均需携带登录 Token（Redis 中 `login:token:` 前缀）。

## 项目结构

```
src/main/java/com/ticketseckill
├── config          # Redisson、CORS、MVC 拦截器、票档库存预热等配置
├── controller      # 用户 / 演出 / 票档 / 订单
├── service         # 业务接口与实现（含秒杀、异步订单消费）
├── mapper          # MyBatis-Plus Mapper
├── entity / dto    # 实体与传输对象
└── utils           # CacheClient、RedisIdWorker、登录拦截器等工具

src/main/resources
├── seckill.lua     # 秒杀原子脚本
├── cancel.lua      # 取消订单回滚脚本
└── db/init.sql     # 建表与示例数据
```

## 声明

本项目仅用于 Redis 高并发场景的学习与实践，未接入真实支付与短信服务。
