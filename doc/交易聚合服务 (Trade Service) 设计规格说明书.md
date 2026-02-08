# 交易聚合服务 (Trade Service) 设计规格说明书

> **版本**: v1.1  
> **更新日期**: 2026-01-20  
> **文档状态**: 初稿

---

## 目录

1. [服务概述](#1-服务概述-service-overview)
2. [核心功能模块](#2-核心功能模块-core-modules)
3. [系统架构设计](#3-系统架构设计-architecture-design)
4. [订单状态机](#4-订单状态机-order-state-machine)
5. [核心流程：普通下单与支付路由](#5-核心流程普通下单与支付路由)
6. [核心流程：秒杀下单](#6-核心流程秒杀下单)
7. [核心流程：逆向交易](#7-核心流程逆向交易退款取消)
8. [支付方式与优惠规则](#8-支付方式与优惠规则)
9. [接口定义](#9-接口定义-api-specification)
10. [异常处理与补偿机制](#10-异常处理与补偿机制-reliability)
11. [安全与风控设计](#11-安全与风控设计)
12. [可观测性设计](#12-可观测性设计)

---

## 1. 服务概述 (Service Overview)

**交易聚合服务 (Trade Service)**，也称为交易中心或 BFF (Backend for Frontend) 层，是电商交易链路的"总指挥官"。

### 1.1 核心定位

| 定位       | 说明                                                            |
|----------|---------------------------------------------------------------|
| **上游对接** | 直接响应客户端（APP/Web/小程序）的结算页预览、下单请求                               |
| **下游编排** | 负责协调 商品、用户、优惠券、订单、支付 等基础原子服务                                  |
| **职责边界** | 只处理交易流程的编排、校验、算价和路由，**不持久化核心业务数据**（订单数据落库由订单服务负责，库存数据由商品服务负责） |

### 1.2 关键业务特性

| 特性          | 描述                               |
|-------------|----------------------------------|
| **支付互斥路由**  | 支持"纯积分结算"与"现金/三方支付"的互斥逻辑，不支持混合支付 |
| **分布式事务协调** | 保证库存预占、优惠券冻结、订单落库的一致性            |
| **高并发防护**   | 作为流量入口，集成限流、熔断及防重（幂等）机制          |
| **秒杀分流**    | 秒杀流量前置拦截，基于 Redis + MQ 实现削峰填谷    |

### 1.3 服务边界与依赖

```
┌─────────────────────────────────────────────────────────────────────┐
│                      Trade Service 职责范围                          │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ 交易流程编排        ✅ 价格计算与校验      ✅ 支付路由决策        │
│  ✅ 幂等性保障          ✅ 分布式事务协调      ✅ 秒杀流量分流        │
│  ✅ 异常补偿触发        ✅ 交易快照生成                              │
├─────────────────────────────────────────────────────────────────────┤
│  ❌ 订单数据持久化 (OrderService)                                    │
│  ❌ 库存数据管理 (ProductService)                                    │
│  ❌ 优惠券规则管理 (CouponService)                                   │
│  ❌ 用户积分管理 (UserService)                                       │
│  ❌ 支付渠道对接 (PaymentService)                                    │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 2. 核心功能模块 (Core Modules)

| 功能模块                  | 职责描述   | 关键逻辑                                           |
|-----------------------|--------|------------------------------------------------|
| **交易预览 (Preview)**    | 结算页渲染  | 获取商品快照、校验库存、计算最优优惠券、计算运费、返回应付金额（或积分）、生成幂等Token |
| **普通下单 (Submit)**     | 核心下单接口 | 幂等校验 → 锁库存 → 锁优惠券 → 创建订单 → 发起支付                |
| **秒杀下单 (Flash Sale)** | 秒杀专用接口 | 资格校验 → Redis预扣库存 → MQ异步削峰 → 后台创建订单             |
| **支付路由 (Router)**     | 支付策略分发 | 根据 `payType` 决定是调用"用户服务扣积分"还是"支付服务起调微信/支付宝"    |
| **逆向交易 (Reverse)**    | 关单与退款  | 监听超时关单消息/用户取消请求，协调释放库存、解冻优惠券、退回积分/退款           |
| **交易查询 (Query)**      | 订单状态查询 | 支付结果轮询、订单详情查询                                  |

---

## 3. 系统架构设计 (Architecture Design)

### 3.1 整体架构图

```mermaid
graph TB
    %% 节点定义
    Client("客户端<br/>App/H5/小程序")
    Gateway("API 网关<br/>鉴权/限流/路由")
    
    subgraph Core_Business [交易核心域]
        TradeService("交易聚合服务<br/>(BFF)<br/>流程编排/算价")
    end

    subgraph Domain_Services [基础领域服务]
        direction LR
        UserService("用户服务<br/>积分/地址/会员")
        ProductService("商品服务<br/>SKU/库存/价格")
        CouponService("优惠券服务<br/>券管理/核销")
        OrderService("订单服务<br/>订单存储/状态")
        PayService("支付服务<br/>微信/支付宝")
    end

    subgraph Infrastructure [基础设施]
        Redis("Redis<br/>缓存/分布式锁/库存")
        MQ("RocketMQ<br/>削峰/延迟消息")
        DB[("数据库")]
    end

    %% 连线关系
    Client --> Gateway
    Gateway --> TradeService
    
    TradeService -- "1.查信息/锁库存" --> ProductService
    TradeService -- "2.算费/锁券/核销" --> CouponService
    TradeService -- "3.查积分/扣积分" --> UserService
    TradeService -- "4.落单/更新状态" --> OrderService
    TradeService -- "5.发起支付/退款" --> PayService

    TradeService -.-> Redis
    TradeService -.-> MQ
    
    Domain_Services -.-> DB
```

### 3.2 模块交互说明

| 交互步骤 | 调用方向            | 说明                     |
|------|-----------------|------------------------|
| ①    | Trade → Product | 查询商品信息、校验库存、锁定/释放库存    |
| ②    | Trade → Coupon  | 查询可用券、计算优惠、锁定/核销/释放优惠券 |
| ③    | Trade → User    | 查询积分余额、扣减/回退积分、查询收货地址  |
| ④    | Trade → Order   | 创建订单、更新订单状态、查询订单       |
| ⑤    | Trade → Payment | 申请预支付、查询支付状态、发起退款      |

---

## 4. 订单状态机 (Order State Machine)

### 4.1 状态定义

| 状态码         | 状态名称 | 说明                     |
|-------------|------|------------------------|
| `CREATED`   | 待支付  | 订单已创建，等待用户支付           |
| `PAYING`    | 支付中  | 用户已唤起支付，等待第三方回调（仅线上支付） |
| `PAID`      | 已支付  | 支付完成，等待发货              |
| `SHIPPED`   | 已发货  | 商家已发货，等待用户确认收货         |
| `COMPLETED` | 已完成  | 用户确认收货，交易完成            |
| `CLOSED`    | 已关闭  | 超时未支付/用户取消（支付前）        |
| `REFUNDING` | 退款中  | 用户申请退款，处理中             |
| `REFUNDED`  | 已退款  | 退款完成                   |

### 4.2 状态流转图

```mermaid
stateDiagram-v2
    [*] --> CREATED: 创建订单
    
    CREATED --> PAYING: 唤起支付(线上)
    CREATED --> PAID: 积分支付成功
    CREATED --> CLOSED: 超时/用户取消
    
    PAYING --> PAID: 支付回调成功
    PAYING --> CREATED: 支付失败/取消
    PAYING --> CLOSED: 支付超时
    
    PAID --> SHIPPED: 商家发货
    PAID --> REFUNDING: 用户申请退款
    
    SHIPPED --> COMPLETED: 确认收货
    SHIPPED --> REFUNDING: 用户申请退款
    
    REFUNDING --> REFUNDED: 退款成功
    REFUNDING --> PAID: 退款拒绝
    REFUNDING --> SHIPPED: 退款拒绝(已发货)
    
    COMPLETED --> [*]
    CLOSED --> [*]
    REFUNDED --> [*]
```

### 4.3 状态流转规则

| 当前状态      | 允许的目标状态     | 触发条件               |
|-----------|-------------|--------------------|
| `CREATED` | `PAYING`    | 用户唤起线上支付           |
| `CREATED` | `PAID`      | 积分支付成功             |
| `CREATED` | `CLOSED`    | 超时30分钟 / 用户主动取消    |
| `PAYING`  | `PAID`      | 第三方支付回调成功          |
| `PAYING`  | `CREATED`   | 支付失败，可重新支付         |
| `PAID`    | `SHIPPED`   | 商家发货               |
| `PAID`    | `REFUNDING` | 用户申请仅退款            |
| `SHIPPED` | `COMPLETED` | 用户确认收货 / 自动确认(15天) |
| `SHIPPED` | `REFUNDING` | 用户申请退货退款           |

---

## 5. 核心流程：普通下单与支付路由

### 5.1 时序图

```mermaid
sequenceDiagram
    autonumber
    actor User as 用户
    participant Trade as 交易聚合服务
    participant Product as 商品服务
    participant Coupon as 优惠券服务
    participant Order as 订单服务
    participant UserSvc as 用户服务(积分)
    participant Payment as 支付服务
    participant MQ as 消息队列

    User->>Trade: 1. 提交订单 (商品, 优惠券, 支付方式)
    
    Note over Trade: Step 1: 基础校验
    Trade->>Trade: 幂等Token校验 (防重复提交)
    Trade->>Trade: 参数签名校验 (防篡改)
    Trade->>Product: 校验商品状态 (上下架/价格)
    Product-->>Trade: 返回商品快照
    
    Note over Trade: Step 2: 资源预占 (Try阶段)
    Trade->>Product: 锁定库存 (Lock Stock)
    Product-->>Trade: 锁定成功
    
    alt 使用优惠券
        Trade->>Coupon: 锁定优惠券 (Lock Coupon)
        Coupon-->>Trade: 锁定成功
    end
    
    Note over Trade: Step 3: 价格计算
    Trade->>Trade: 计算商品金额、运费、优惠金额
    Trade->>Trade: 校验价格一致性 (与Preview对比)
    
    Note over Trade: Step 4: 创建订单
    Trade->>Order: 创建订单 (Status=CREATED)
    Order-->>Trade: 返回 OrderID
    
    Trade->>MQ: 发送"订单超时自动取消"延迟消息(30min)

    Note over Trade: Step 5: 支付路由策略
    
    alt 方式A: 积分支付 (Points)
        Trade->>UserSvc: 查询积分余额
        UserSvc-->>Trade: 返回余额
        Trade->>Trade: 校验积分是否充足
        Trade->>UserSvc: 扣减积分 (幂等Key=OrderID)
        alt 扣减成功
            UserSvc-->>Trade: Success
            Trade->>Order: 更新状态 -> PAID
            Trade->>Coupon: 核销优惠券
            Trade->>Product: 确认扣减库存
            Trade->>MQ: 发送"支付成功"事件
            Trade-->>User: 下单成功
        else 扣减失败
            UserSvc-->>Trade: Fail
            Trade->>Order: 更新状态 -> CLOSED
            Trade->>Product: 释放库存
            Trade->>Coupon: 释放优惠券
            Trade-->>User: 支付失败
        end

    else 方式B: 线上支付 (Online)
        Trade->>Payment: 申请预支付 (WeChat/Alipay)
        Payment-->>Trade: 返回支付参数 (prepay_id/PayUrl)
        Trade->>Order: 更新状态 -> PAYING
        Trade-->>User: 返回支付唤起参数
        
        Note over User,Payment: 异步支付流程
        User->>Payment: 客户端唤起收银台支付
        Payment->>Payment: 用户完成支付
        Payment->>Trade: 支付回调通知
        Trade->>Order: 更新状态 -> PAID
        Trade->>Coupon: 核销优惠券
        Trade->>Product: 确认扣减库存
        Trade->>MQ: 发送"支付成功"事件
    end
```

### 5.2 流程图

```mermaid
flowchart TD
    Start([用户发起下单]) --> CheckToken{幂等Token校验}
    
    CheckToken -- 重复请求 --> ReturnDup[返回:重复提交]
    CheckToken -- 通过 --> CheckSign{参数签名校验}
    
    CheckSign -- 失败 --> ReturnInvalid[返回:参数非法]
    CheckSign -- 通过 --> CheckProduct[校验商品:上下架/库存/限购]
    
    CheckProduct -- 不可购买 --> ReturnNoSale[返回:商品不可购买]
    CheckProduct -- 可购买 --> LockStock[锁定库存]
    
    LockStock -- 库存不足 --> ReturnNoStock[返回:库存不足]
    LockStock -- 成功 --> CheckCoupon{是否使用优惠券?}
    
    CheckCoupon -- 是 --> LockCoupon[锁定优惠券]
    CheckCoupon -- 否 --> CalcPrice[计算价格]
    
    LockCoupon -- 券不可用 --> UnlockStock1[释放库存] --> ReturnCouponErr[返回:优惠券不可用]
    LockCoupon -- 成功 --> CalcPrice
    
    CalcPrice --> VerifyPrice{价格一致性校验}
    VerifyPrice -- 不一致 --> UnlockAll1[释放库存+优惠券] --> ReturnPriceErr[返回:价格已变动]
    VerifyPrice -- 一致 --> CreateOrder[创建订单 Status=CREATED]
    
    CreateOrder --> SendDelayMsg[发送30分钟延迟关单消息]
    SendDelayMsg --> CheckPayType{支付方式?}
    
    %% 积分支付分支
    CheckPayType -- 积分支付 --> CheckPoints{积分余额充足?}
    CheckPoints -- 不足 --> CloseOrder1[关闭订单] --> UnlockAll2[释放库存+优惠券] --> ReturnPointErr[返回:积分不足]
    CheckPoints -- 充足 --> DeductPoints[扣减积分]
    
    DeductPoints -- 成功 --> UpdatePaid[订单状态->PAID]
    DeductPoints -- 失败 --> CloseOrder1
    
    UpdatePaid --> UseCoupon[核销优惠券]
    UseCoupon --> ConfirmStock[确认库存扣减]
    ConfirmStock --> SendSuccessMsg[发送支付成功事件]
    SendSuccessMsg --> ReturnSuccess([返回:下单成功])
    
    %% 线上支付分支
    CheckPayType -- 线上支付 --> CallPayment[调用支付服务获取预支付参数]
    CallPayment --> UpdatePaying[订单状态->PAYING]
    UpdatePaying --> ReturnPayParam([返回:支付参数])
```

---

## 6. 核心流程：秒杀下单

### 6.1 秒杀特殊规则

| 规则项         | 说明                      |
|-------------|-------------------------|
| **不可使用优惠券** | 秒杀商品已是特价，不叠加优惠券         |
| **支付方式**    | 仅支持线上支付（微信/支付宝），不支持积分支付 |
| **库存预扣**    | 使用 Redis 预扣，异步落库        |
| **限购规则**    | 每人限购 1 件（可配置）           |
| **有效期**     | 秒杀订单 10 分钟内未支付自动取消（可配置） |

### 6.2 秒杀时序图

```mermaid
sequenceDiagram
    autonumber
    actor User as 用户
    participant Trade as 交易聚合服务
    participant Redis as Redis
    participant MQ as 消息队列
    participant Order as 订单服务
    participant Product as 商品服务
    participant Payment as 支付服务

    User->>Trade: 1. 秒杀下单请求 (activityId, skuId)
    
    Note over Trade: Step 1: 前置校验
    Trade->>Trade: 幂等Token校验
    Trade->>Redis: 校验活动状态 (是否在秒杀时间内)
    Redis-->>Trade: 活动进行中
    
    Trade->>Redis: 校验用户购买资格 (是否已抢购)
    Redis-->>Trade: 未购买过
    
    Note over Trade: Step 2: Redis 预扣库存
    Trade->>Redis: DECR 库存 (Lua脚本原子操作)
    
    alt 库存扣减失败
        Redis-->>Trade: 库存不足
        Trade-->>User: 秒杀已结束/已售罄
    else 库存扣减成功
        Redis-->>Trade: 扣减成功，剩余库存N
        Trade->>Redis: 标记用户已抢购
        
        Note over Trade: Step 3: 异步创建订单
        Trade->>MQ: 发送秒杀订单消息 (userId, skuId, activityId)
        Trade-->>User: 抢购成功，请尽快支付
        
        Note over MQ,Order: 异步消费流程
        MQ->>Trade: 消费秒杀订单消息
        Trade->>Product: 锁定真实库存
        Product-->>Trade: 锁定成功
        Trade->>Order: 创建订单 (type=FLASH_SALE, status=CREATED)
        Order-->>Trade: 返回OrderID
        Trade->>MQ: 发送延迟关单消息 (10分钟)
        Trade->>User: 推送订单创建通知 (WebSocket/Push)
    end
    
    Note over User,Payment: 用户支付流程
    User->>Trade: 获取支付参数 (orderId)
    Trade->>Payment: 申请预支付
    Payment-->>Trade: 返回支付参数
    Trade-->>User: 返回支付参数
    
    User->>Payment: 完成支付
    Payment->>Trade: 支付回调
    Trade->>Order: 更新状态 -> PAID
    Trade->>Product: 确认库存扣减
    Trade->>MQ: 发送支付成功事件
```

### 6.3 秒杀流程图

```mermaid
flowchart TD
    Start([秒杀请求]) --> CheckToken{幂等Token校验}
    
    CheckToken -- 重复 --> ReturnDup[返回:请勿重复提交]
    CheckToken -- 通过 --> CheckActivity{活动状态?}
    
    CheckActivity -- 未开始 --> ReturnNotStart[返回:活动未开始]
    CheckActivity -- 已结束 --> ReturnEnd[返回:活动已结束]
    CheckActivity -- 进行中 --> CheckQualify{用户资格校验}
    
    CheckQualify -- 已购买过 --> ReturnBought[返回:您已抢购过]
    CheckQualify -- 黑名单用户 --> ReturnBlack[返回:无法参与活动]
    CheckQualify -- 通过 --> RedisDecr[Redis预扣库存<br/>Lua脚本原子操作]
    
    RedisDecr -- 库存不足 --> ReturnSoldOut[返回:已售罄]
    RedisDecr -- 扣减成功 --> MarkUser[Redis标记用户已抢购]
    
    MarkUser --> SendMQ[发送MQ消息异步创建订单]
    SendMQ --> ReturnQueue([返回:抢购成功,请等待])
    
    subgraph Async [异步处理]
        ConsumeMQ[消费MQ消息] --> LockRealStock[锁定数据库真实库存]
        LockRealStock -- 失败 --> RollbackRedis[回滚Redis库存+用户标记]
        LockRealStock -- 成功 --> CreateFlashOrder[创建秒杀订单]
        CreateFlashOrder --> SendDelay[发送10分钟延迟关单消息]
        SendDelay --> NotifyUser[推送用户:订单已创建]
    end
```

### 6.4 Redis 库存预扣 Lua 脚本

```lua
-- 秒杀库存预扣脚本
-- KEYS[1]: 库存Key, KEYS[2]: 用户购买记录Key
-- ARGV[1]: 用户ID, ARGV[2]: 扣减数量(通常为1)

-- 检查用户是否已购买
local bought = redis.call('SISMEMBER', KEYS[2], ARGV[1])
if bought == 1 then
    return -1  -- 已购买过
end

-- 检查并扣减库存
local stock = tonumber(redis.call('GET', KEYS[1]) or 0)
if stock < tonumber(ARGV[2]) then
    return 0  -- 库存不足
end

-- 扣减库存
redis.call('DECRBY', KEYS[1], ARGV[2])
-- 记录用户已购买
redis.call('SADD', KEYS[2], ARGV[1])

return 1  -- 成功
```

---

## 7. 核心流程：逆向交易（退款/取消）

### 7.1 逆向交易场景

| 场景            | 触发条件         | 处理逻辑                              |
|---------------|--------------|-----------------------------------|
| **超时关单**      | 订单创建后30分钟未支付 | 释放库存 + 释放优惠券 + 订单状态→CLOSED        |
| **用户取消(未支付)** | 用户主动取消待支付订单  | 释放库存 + 释放优惠券 + 订单状态→CLOSED        |
| **用户取消(已支付)** | 用户申请退款(未发货)  | 退款 + 释放库存 + 回退优惠券 + 订单状态→REFUNDED |
| **退货退款**      | 用户申请退货(已发货)  | 审核 → 用户退货 → 确认收货 → 退款 → 回退库存      |
| **仅退款**       | 用户申请仅退款(已发货) | 审核 → 退款 → 不回退库存                   |

### 7.2 超时关单流程

```mermaid
sequenceDiagram
    autonumber
    participant MQ as 消息队列(延迟)
    participant Trade as 交易聚合服务
    participant Order as 订单服务
    participant Product as 商品服务
    participant Coupon as 优惠券服务
    participant UserSvc as 用户服务

    MQ->>Trade: 延迟消息到期: 检查订单 {orderId}
    Trade->>Order: 查询订单状态
    Order-->>Trade: 返回订单信息
    
    alt 订单已支付
        Trade->>Trade: 忽略消息，无需处理
    else 订单未支付 (CREATED/PAYING)
        Trade->>Order: 更新状态 -> CLOSED
        Order-->>Trade: 更新成功
        
        Trade->>Product: 释放库存
        Product-->>Trade: 释放成功
        
        alt 有锁定的优惠券
            Trade->>Coupon: 释放优惠券
            Coupon-->>Trade: 释放成功
        end
        
        Trade->>MQ: 发送"订单关闭"事件
    end
```

### 7.3 退款流程(已支付)

```mermaid
sequenceDiagram
    autonumber
    actor User as 用户
    participant Trade as 交易聚合服务
    participant Order as 订单服务
    participant Payment as 支付服务
    participant UserSvc as 用户服务
    participant Product as 商品服务
    participant Coupon as 优惠券服务

    User->>Trade: 申请退款 (orderId, reason)
    Trade->>Order: 查询订单
    Order-->>Trade: 返回订单信息
    
    Trade->>Trade: 校验退款条件 (状态/时效)
    Trade->>Order: 更新状态 -> REFUNDING
    
    alt 线上支付订单
        Trade->>Payment: 发起退款 (原支付流水号)
        Payment->>Payment: 调用第三方退款接口
        Payment-->>Trade: 退款发起成功
        
        Note over Payment: 异步等待第三方退款结果
        Payment->>Trade: 退款回调通知
    else 积分支付订单
        Trade->>UserSvc: 回退积分 (userId, points)
        UserSvc-->>Trade: 回退成功
    end
    
    Trade->>Order: 更新状态 -> REFUNDED
    Trade->>Product: 释放/回退库存
    
    alt 有使用优惠券
        Trade->>Coupon: 回退优惠券 (恢复可用)
        Coupon-->>Trade: 回退成功
    end
    
    Trade-->>User: 退款成功通知
```

---

## 8. 支付方式与优惠规则

### 8.1 支付方式互斥规则

| 支付方式        | 说明               | 是否可用优惠券 |
|-------------|------------------|---------|
| **纯积分支付**   | 全额使用积分抵扣，不走第三方支付 | ✅ 可以使用  |
| **线上支付**    | 微信支付 / 支付宝       | ✅ 可以使用  |
| **积分+现金混合** | ❌ **不支持**        | -       |

> **重要**：积分支付和线上支付二者互斥，用户下单时只能选择其一。

### 8.2 优惠券使用规则

| 场景          | 是否可用优惠券 | 说明            |
|-------------|---------|---------------|
| 普通下单 - 积分支付 | ✅ 可以    | 优惠后的金额折算成积分   |
| 普通下单 - 线上支付 | ✅ 可以    | 优惠后的金额进行支付    |
| 秒杀下单        | ❌ 不可以   | 秒杀价已是最低价，不叠加券 |

### 8.3 优惠券状态流转

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE: 发放优惠券
    
    AVAILABLE --> LOCKED: 下单锁定
    LOCKED --> AVAILABLE: 订单取消/超时
    LOCKED --> USED: 支付成功核销
    
    USED --> AVAILABLE: 退款回退
    
    AVAILABLE --> EXPIRED: 过期
    EXPIRED --> [*]
    USED --> [*]: 已使用(正常结束)
```

### 8.4 积分规则

| 规则项      | 说明                 |
|----------|--------------------|
| 积分价值     | 100积分 = 1元 (可配置)   |
| 最低积分支付门槛 | 订单金额需 ≥ 100积分可兑换金额 |
| 积分获取     | 订单完成后按消费金额 1% 返还积分 |
| 积分有效期    | 获取后 1 年内有效         |

---

## 9. 接口定义 (API Specification)

### 9.1 交易预览

**结算页渲染，返回商品信息、可用优惠、价格计算结果**

```
POST /api/trade/preview
```

**Request:**

```json
{
  "skuList": [
    {"skuId": 1001, "count": 2},
    {"skuId": 1002, "count": 1}
  ],
  "addressId": "addr_001",
  "couponId": "c_999",        // 可选，不传则返回最优券推荐
  "paymentType": 1            // 可选，1:线上支付 2:积分支付
}
```

**Response:**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "orderToken": "tk_abc123def456",   // 幂等Token，提交订单时使用
    "expireTime": 1737373200000,       // Token过期时间
    "items": [
      {
        "skuId": 1001,
        "skuName": "商品A",
        "price": 9900,                 // 单价，单位分
        "count": 2,
        "stock": 50,                   // 可用库存
        "imageUrl": "https://..."
      }
    ],
    "address": {
      "addressId": "addr_001",
      "receiverName": "张三",
      "phone": "138****8888",
      "fullAddress": "北京市朝阳区..."
    },
    "priceInfo": {
      "totalAmount": 29700,            // 商品总额
      "freightAmount": 0,              // 运费
      "discountAmount": 1000,          // 优惠金额
      "payAmount": 28700,              // 实付金额
      "payPoints": 287000              // 如选积分支付，所需积分
    },
    "couponInfo": {
      "selectedCoupon": {
        "couponId": "c_999",
        "name": "满200减10",
        "discountAmount": 1000
      },
      "availableCoupons": [...]        // 可用优惠券列表
    },
    "pointsInfo": {
      "available": 500000,             // 可用积分
      "canUsePoints": true,            // 是否可使用积分支付
      "pointsPayEnabled": true         // 积分支付开关
    },
    "paymentOptions": [
      {"type": 1, "name": "微信支付", "enabled": true},
      {"type": 2, "name": "支付宝", "enabled": true},
      {"type": 3, "name": "积分支付", "enabled": true}
    ]
  }
}
```

---

### 9.2 提交订单（普通）

**核心下单接口**

```
POST /api/trade/submit
```

**Request:**

```json
{
  "orderToken": "tk_abc123def456",     // 幂等Token
  "addressId": "addr_001",
  "paymentType": 1,                    // 1:微信 2:支付宝 3:积分
  "items": [
    {"skuId": 1001, "count": 2}
  ],
  "couponId": "c_999",                 // 可选
  "remark": "请尽快发货",              // 可选，买家留言
  "sign": "a1b2c3d4e5f6..."           // 参数签名，防篡改
}
```

**Response (线上支付):**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "orderId": "202601201234567890",
    "orderStatus": "PAYING",
    "paymentType": 1,
    "payAmount": 28700,
    "payParams": {                     // 支付参数，用于唤起收银台
      "prepayId": "wx201601...",
      "nonceStr": "abc123",
      "timeStamp": "1737373200",
      "signType": "RSA",
      "paySign": "xxxxx"
    }
  }
}
```

**Response (积分支付):**

```json
{
  "code": 0,
  "message": "success", 
  "data": {
    "orderId": "202601201234567890",
    "orderStatus": "PAID",
    "paymentType": 3,
    "usedPoints": 287000,
    "remainPoints": 213000
  }
}
```

---

### 9.3 秒杀下单

**秒杀专用接口，走独立的高并发通道**

```
POST /api/trade/flash-sale/submit
```

**Request:**

```json
{
  "orderToken": "tk_flash_abc123",
  "activityId": "act_001",
  "skuId": 2001,
  "addressId": "addr_001"
}
```

**Response:**

```json
{
  "code": 0,
  "message": "抢购成功，请等待订单创建",
  "data": {
    "status": "QUEUING",               // QUEUING:排队中 SUCCESS:抢购成功 FAILED:未抢到
    "queuePosition": 156,              // 排队位置（可选）
    "estimatedTime": 3                 // 预计等待时间(秒)
  }
}
```

---

### 9.4 查询秒杀结果

**轮询秒杀订单创建状态**

```
GET /api/trade/flash-sale/result?activityId={activityId}&skuId={skuId}
```

**Response:**

```json
{
  "code": 0,
  "data": {
    "status": "SUCCESS",               // QUEUING/SUCCESS/FAILED
    "orderId": "202601201234567890",   // 成功时返回
    "message": "订单已创建，请在10分钟内完成支付"
  }
}
```

---

### 9.5 取消订单

**用户主动取消未支付订单**

```
POST /api/trade/order/{orderId}/cancel
```

**Request:**

```json
{
  "reason": "不想要了"                 // 可选，取消原因
}
```

**Response:**

```json
{
  "code": 0,
  "message": "订单取消成功",
  "data": {
    "orderId": "202601201234567890",
    "orderStatus": "CLOSED",
    "refundPoints": 0,                 // 如有积分退回
    "refundCoupon": true               // 是否有优惠券退回
  }
}
```

---

### 9.6 申请退款

**用户申请退款（已支付订单）**

```
POST /api/trade/order/{orderId}/refund
```

**Request:**

```json
{
  "type": 1,                           // 1:仅退款 2:退货退款
  "reason": "商品质量问题",
  "amount": 28700,                     // 申请退款金额
  "images": ["url1", "url2"]           // 凭证图片
}
```

**Response:**

```json
{
  "code": 0,
  "message": "退款申请已提交",
  "data": {
    "refundId": "RF202601201234",
    "status": "PENDING",               // PENDING:待审核 APPROVED:已同意 REJECTED:已拒绝
    "estimatedTime": "1-3个工作日"
  }
}
```

---

### 9.7 订单状态查询

**支付结果轮询 / 订单状态查询**

```
GET /api/trade/order/{orderId}/status
```

**Response:**

```json
{
  "code": 0,
  "data": {
    "orderId": "202601201234567890",
    "orderStatus": "PAID",
    "paymentType": 1,
    "payTime": 1737373200000,
    "payAmount": 28700
  }
}
```

---

### 9.8 支付回调（内部接口）

**第三方支付回调通知，由支付服务转发**

```
POST /api/trade/internal/payment/callback
```

**Request:**

```json
{
  "orderId": "202601201234567890",
  "paymentId": "pay_wx_abc123",
  "transactionId": "420000xxxx",       // 第三方交易号
  "payStatus": "SUCCESS",              // SUCCESS/FAILED
  "payTime": 1737373200000,
  "sign": "xxxxx"                      // 签名校验
}
```

---

### 9.9 接口错误码

| 错误码    | 说明          |
|--------|-------------|
| `0`    | 成功          |
| `1001` | 参数校验失败      |
| `1002` | 签名校验失败      |
| `2001` | Token无效或已过期 |
| `2002` | 重复提交        |
| `3001` | 商品不存在       |
| `3002` | 商品已下架       |
| `3003` | 库存不足        |
| `3004` | 超出限购数量      |
| `4001` | 优惠券不可用      |
| `4002` | 优惠券已过期      |
| `4003` | 优惠券不满足使用条件  |
| `5001` | 积分不足        |
| `5002` | 积分支付不可用     |
| `6001` | 订单不存在       |
| `6002` | 订单状态异常      |
| `6003` | 订单已取消       |
| `7001` | 支付失败        |
| `7002` | 支付超时        |
| `8001` | 秒杀活动未开始     |
| `8002` | 秒杀活动已结束     |
| `8003` | 已抢购过        |
| `8004` | 秒杀已售罄       |
| `9999` | 系统繁忙        |

---

## 10. 异常处理与补偿机制 (Reliability)

### 10.1 超时未支付

| 项目       | 说明                                         |
|----------|--------------------------------------------|
| **触发时机** | 普通订单30分钟，秒杀订单10分钟                          |
| **实现机制** | RocketMQ 延迟消息                              |
| **处理流程** | 收到消息 → 查询订单状态 → 若未支付 → 释放库存 → 释放优惠券 → 订单关闭 |
| **幂等保障** | 基于订单状态判断，已支付/已关闭的订单直接忽略                    |

### 10.2 分布式事务失败

| 场景            | 解决方案                 |
|---------------|----------------------|
| 锁库存成功，锁优惠券失败  | Catch异常，调用释放库存接口     |
| 资源锁定成功，创建订单失败 | Catch异常，调用释放库存+优惠券接口 |
| 扣积分成功，更新订单失败  | 积分扣减接口支持幂等重试，或通过对账补偿 |

**建议方案**：

- 高并发场景：采用 **Best Effort (最大努力)** + **定时对账补偿**
- 强一致性场景：采用 **Seata AT模式** 或 **本地消息表**

### 10.3 积分支付悬挂

| 场景            | 解决方案                                 |
|---------------|--------------------------------------|
| 积分扣减请求超时      | 积分服务支持幂等（基于orderId），Trade Service 重试 |
| 积分已扣但响应丢失     | Trade Service 调用积分服务反查接口确认状态         |
| 积分扣减成功但订单更新失败 | 定时任务扫描异常订单，自动对账补偿                    |

### 10.4 支付回调丢失

| 场景           | 解决方案            |
|--------------|-----------------|
| 第三方支付成功但回调丢失 | 定时任务主动查询第三方支付状态 |
| 回调处理失败       | 记录失败日志，定时任务重试处理 |

### 10.5 补偿机制架构

```mermaid
flowchart LR
    subgraph 实时处理
        A[下单请求] --> B{处理成功?}
        B -- 是 --> C[正常响应]
        B -- 否 --> D[显式回滚]
    end
    
    subgraph 异步补偿
        E[延迟消息消费] --> F{状态正确?}
        F -- 是 --> G[忽略]
        F -- 否 --> H[触发补偿]
    end
    
    subgraph 定时对账
        I[定时任务] --> J[扫描异常订单]
        J --> K[对比各服务数据]
        K --> L{一致?}
        L -- 是 --> M[标记正常]
        L -- 否 --> N[告警+自动/人工补偿]
    end
```

---

## 11. 安全与风控设计

### 11.1 防重复提交

| 机制          | 说明                                   |
|-------------|--------------------------------------|
| **Token机制** | Preview接口生成一次性Token，Submit时校验并消费     |
| **Token存储** | Redis + TTL，防止重复使用                   |
| **Token格式** | `userId + timestamp + random + sign` |

### 11.2 参数签名防篡改

```
签名规则：
1. 将请求参数按key字母升序排列
2. 拼接为 key1=value1&key2=value2&... 格式
3. 拼接appSecret
4. 进行 MD5/SHA256 签名
5. 请求时携带 sign 参数

示例：
原始参数：skuId=1001, count=2, price=9900
待签名串：count=2&price=9900&skuId=1001&secret=xxx
签名结果：MD5(待签名串) = a1b2c3d4...
```

### 11.3 限购规则

| 限购维度 | 说明              | 实现方式       |
|------|-----------------|------------|
| 单笔限购 | 单个SKU每次最多购买N件   | 下单时校验      |
| 累计限购 | 单个SKU用户总共最多购买N件 | 查询历史订单     |
| 活动限购 | 活动期间每人限购N件      | Redis 计数器  |
| 时间限购 | 每天/每周限购N件       | Redis 滑动窗口 |

### 11.4 下单频率限制

| 限制规则    | 阈值      | 处理方式         |
|---------|---------|--------------|
| 单用户下单频率 | 10次/分钟  | 超限返回"操作过于频繁" |
| 单IP下单频率 | 100次/分钟 | 超限触发验证码      |
| 秒杀请求频率  | 5次/秒/用户 | 超限直接拒绝       |

### 11.5 风控黑名单

| 黑名单类型 | 触发条件        | 限制内容   |
|-------|-------------|--------|
| 恶意刷单  | 短时间大量下单不支付  | 禁止参与秒杀 |
| 黄牛账号  | 异常收货地址/设备特征 | 限制购买数量 |
| 欺诈账号  | 多次恶意退款      | 禁止退款   |

---

## 12. 可观测性设计

### 12.1 关键埋点

| 埋点位置 | 埋点内容                              | 用途     |
|------|-----------------------------------|--------|
| 下单入口 | userId, skuId, payType, timestamp | 流量分析   |
| 锁库存  | orderId, skuId, lockTime, result  | 库存异常排查 |
| 支付发起 | orderId, payType, amount          | 支付转化分析 |
| 支付回调 | orderId, payResult, callbackTime  | 支付成功率  |
| 异常发生 | errorCode, errorMsg, stackTrace   | 问题定位   |

### 12.2 核心监控指标

| 指标名称    | 告警阈值      | 说明       |
|---------|-----------|----------|
| 下单成功率   | < 95%     | 5分钟滑动窗口  |
| 支付成功率   | < 90%     | 5分钟滑动窗口  |
| 平均下单耗时  | > 500ms   | P99      |
| 超时关单数   | > 1000/小时 | 业务异常信号   |
| 库存锁定失败率 | > 10%     | 可能存在超卖风险 |
| 秒杀接口QPS | > 10000   | 需要扩容     |

### 12.3 链路追踪

- **推荐工具**：SkyWalking / Zipkin / Jaeger
- **TraceId 透传**：在所有 RPC 调用中透传 traceId，便于全链路追踪
- **关键 Span**：
    - `trade.preview` - 交易预览
    - `trade.submit` - 提交订单
    - `trade.lock_stock` - 锁定库存
    - `trade.lock_coupon` - 锁定优惠券
    - `trade.create_order` - 创建订单
    - `trade.payment` - 支付处理

### 12.4 日志规范

```json
{
  "timestamp": "2026-01-20T18:30:00.000+08:00",
  "level": "INFO",
  "traceId": "abc123def456",
  "spanId": "span_001",
  "service": "trade-service",
  "method": "submitOrder",
  "userId": "u_123456",
  "orderId": "202601201234567890",
  "action": "LOCK_STOCK",
  "result": "SUCCESS",
  "duration": 25,
  "extra": {
    "skuId": 1001,
    "count": 2
  }
}
```

---

## 附录 A：技术选型建议

| 组件    | 推荐方案             | 说明                |
|-------|------------------|-------------------|
| RPC框架 | Dubbo / gRPC     | 服务间通信             |
| 消息队列  | RocketMQ         | 延迟消息、事务消息支持好      |
| 缓存    | Redis Cluster    | 分布式锁、库存预扣、Token存储 |
| 分布式事务 | Seata AT / 本地消息表 | 按场景选择             |
| 配置中心  | Nacos / Apollo   | 动态配置              |
| 链路追踪  | SkyWalking       | APM监控             |
| 限流熔断  | Sentinel         | 流量防护              |

---

## 附录 B：待讨论/确认事项

| 序号 | 事项                    | 状态  |
|----|-----------------------|-----|
| 1  | 积分折算比例是否可配置？          | 待确认 |
| 2  | 是否支持购物车批量下单拆单？        | 待确认 |
| 3  | 秒杀订单支付超时时间（10分钟）是否合适？ | 待确认 |
| 4  | 退款是否需要人工审核？           | 待确认 |
| 5  | 是否需要支持多店铺/多商家模式？      | 待确认 |
| 6  | 是否需要开票功能？             | 待确认 |

---

**文档结束**