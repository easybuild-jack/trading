# Trading 交易模块

> 基于 `easyfk` 基础框架的**交易聚合编排层**，本身不持久化订单数据，仅作为流程编排层协调 Goods、Order、User、VIP、Payment 等多个业务模块完成下单与支付流程，同时支持 **Spring Cloud（Feign）** 与 **Apache Dubbo** 两种远程调用方式，方便单体或微服务架构集成。

- **项目版本**：`<latest>`（请以实际发布的最新版本为准）
- **Maven Group**：`com.mcst`
- **构建工具**：Gradle（版本以根 `gradle/wrapper/gradle-wrapper.properties` 为准）
- **JDK**：Java 21+
- **框架**：Spring Boot 3.x、Spring Cloud OpenFeign、Apache Dubbo 3.x、RocketMQ
- **辅助工具**：Lombok、MapStruct Plus、Hutool、Redisson

---

## 一、项目主要功能

1. **商城交易**
   - 单商品下单、多商品下单、购物车结算三种下单方式。

2. **预结算**
   - 下单前实时计算商品价格、运费、优惠券抵扣。

3. **确认下单**
   - 锁定库存 → 冻结积分 → 锁定优惠券 → 创建订单，任一环节失败逆序回滚。

4. **快捷交易**
   - 积分充值、余额充值、VIP 开通 / 续费等非商品交易。

5. **超时关单**
   - 通过 RocketMQ 延时消息，待支付订单超时自动取消并释放资源。

6. **支付回调**
   - 统一接收支付成功通知，按交易类型分发到对应业务处理。

7. **多配送方式**
   - 根据请求参数自动判断快递 / 自提 / 货柜配送。

8. **国际化与可配置**
   - 多语言错误码（基于 `i18n/tradingMessage_*.properties`）。

---

## 二、项目架构设计

### 2.1 模块划分

```
trading
├── trading-api          接口契约层：DTO / Req / Resp / Param / VO / Service API
├── trading-server       服务实现层：Service + ApiServer 实现 + 工具类 + 配置 + 单测
├── trading-prd          Web 表现层：Spring Boot Controller
│   ├── trading-prd-client     C 端接口
│   └── trading-prd-bms        后台管理接口
├── trading-remote       远程调用层（可选接入）
│   ├── trading-cloud-api         Spring Cloud 客户端：Feign 接口 + Api 适配
│   ├── trading-cloud-provider    Spring Cloud 服务端：暴露 /remote/trading/** 的 Controller
│   ├── trading-dubbo-api         Dubbo 接口 + Api 适配
│   └── trading-dubbo-provider    Dubbo 服务端实现
└── doc               数据库脚本与映射规范说明
```

> Trading 模块为**编排型模块**，本身无 `trading-orm` 持久化层与 SQL 脚本，数据由 Order、Goods、User、VIP、Payment 等模块承载。

### 2.2 层次与调用关系

```
┌──────────────────────────────────────────────────────────────────────┐
│  客户端 / 调用方                                                       │
└──────────────────────────────────────────────────────────────────────┘
            │                           │                        │
            ▼                           ▼                        ▼
     ┌────────────┐               ┌────────────┐           ┌────────────┐
     │ trading-prd│               │ trading-   │           │ trading-   │
     │ -client/-  │               │ cloud-api  │           │ dubbo-api  │
     │  bms       │               │ (Feign 客  │           │ (Dubbo 消  │
     │(Controller │               │ 户端+Api)  │           │ 费端+Api)  │
     └────────────┘               └────────────┘           └────────────┘
            │                           │                        │
            │                           │ HTTP                   │ Dubbo RPC
            ▼                           ▼                        ▼
                          ┌──────────────────────────────────────┐
                          │ trading-cloud-provider /              │
                          │ trading-dubbo-provider                │
                          │ （统一委托给 trading-server）          │
                          └──────────────────────────────────────┘
                                              │
                                              ▼
                              ┌──────────────────────────────┐
                              │        trading-server         │
                              │   Service + ApiServer 实现   │
                              │   + RocketMQ 延时消息         │
                              │   + Redisson 分布式锁         │
                              └──────────────────────────────┘
                                              │
            ┌─────────────────┬───────────────┼────────────────┬───────────────┐
            ▼                 ▼               ▼                ▼               ▼
     ┌────────────┐    ┌────────────┐   ┌────────────┐   ┌────────────┐  ┌────────────┐
     │  Goods     │    │   Order    │   │   User     │   │    VIP     │  │  Payment   │
     │ （库存/    │    │ （订单写入/ │   │ （积分/    │   │ （会员/     │  │ （预支付/   │
     │  购物车）  │    │  状态流转）│   │  余额）    │   │  套餐）    │  │  回调）    │
     └────────────┘    └────────────┘   └────────────┘   └────────────┘  └────────────┘
```

### 2.3 关键设计点

- **接口与实现分离**：`trading-api` 只暴露接口与数据模型；`trading-server` 提供本地默认实现，通过 Spring Boot 自动装配以 `@ConditionalOnMissingBean` 形式暴露为 Bean，便于上层覆盖。
- **远程调用可插拔**：`trading-remote` 同时提供 Feign 和 Dubbo 两套客户端，每套又拆出 `-api`（消费端）与 `-provider`（服务端）。消费端把 `IMallTradeApi`、`IQuickTradeApi`、`ITradeCallbackApi` 适配到远程 `Remote`，再通过 `@AutoConfiguration` 注册到容器；服务端把 `trading-server` 的 `Service` 透出成 HTTP / Dubbo 接口。
- **统一参数模型**：遵循 `doc/实体对象映射关系调整指南.md` 中约定的流向（`Sub → Req → Dto → Entity` / `Entity → Dto → Resp`），结合 MapStruct Plus 的 `@AutoMapper` 自动转换。
- **资源预占与回滚**：严格的顺序锁定 + 逆序释放，保证分布式场景下的数据一致性。
- **防重复下单**：tradeToken + Redis 缓存，5 分钟内同一令牌不可重复提交。
- **编排式设计**：Trading 不拥有数据库表，仅作为流程编排层调度 Goods、Order、User、VIP、Payment 等模块。
- **多配送方式**：根据请求参数自动判断快递 / 自提 / 货柜配送。
- **超时关单**：基于 RocketMQ 延时消息，实现待支付订单超时自动取消。
- **支付回调**：统一接收，按 `tradeType` 分发到对应业务处理。

### 2.4 数据模型

> Trading 模块**无独立数据库表**，所有交易数据由下游业务模块（Order / Goods / User / VIP / Payment 等）持久化。

---

## 三、模块详细说明

### 3.1 `trading-api`
- 定义业务接口：
  - `IMallTradeApi`：商城交易（预结算、确认下单、取消、回调）。
  - `IQuickTradeApi`：快捷交易（积分充值、余额充值、VIP 开通 / 续费）。
  - `ITradeCallbackApi`：支付回调处理。
- 维护所有数据传输对象：`dto/`、`request/`、`response/`、`param/`/`vo/`。
- 业务接口方法示例：`previewOrder`、`submitOrder`、`cannelOrderByWaitPay`、`payCallback`、`quickRecharge`、`openOrRenewVip` 等。

### 3.2 `trading-server`
- `service/`：业务 Service（`MallTradeServiceImpl`、`QuickTradeServiceImpl`、`TradeCallbackServiceImpl`）。
- `impl/`：`ApiServer` 实现，继承 `BaseApiServiceImpl`，把 Service 暴露为对应 API。
- `flow/`：交易流程编排（资源锁定、释放、回调处理）。
- `mq/`：RocketMQ 延时消息生产者与消费者（超时关单）。
- `util/`：tradeToken 生成与校验、配送方式解析等工具类。
- `properties/`：`TradingProperties`（`easyfk.config.trading`，配置 tradeToken 有效期、延时消息时长等）。
- `config/TradingServerConfig`：Spring Boot 自动装配入口。
- `src/test/`：基于 JUnit 5 的单元测试。

### 3.3 `trading-prd`
- 基于 `easyfk-web-prd` 的 Spring Boot Web 控制器层。
- 控制器清单：
  - `MallTradeBmsController`：`/api/bms/trade/**`（后台交易查询、关闭、退款）
  - `MallTradeClientController`：`/api/client/trade/**`（预结算、确认下单、取消）
  - `QuickTradeClientController`：`/api/client/trade/quick/**`（快捷交易）
- 通过 `@AuthResource` / `@ResourceController` 注解自动注册权限元数据。

### 3.4 `trading-remote`
- `trading-cloud-api`：`FeignClient` 接口 + 继承 `BaseApiRemoteImpl` 的 `Api` 实现；通过 `TradingApiProperties`（`easyfk.config.remote.trading.service-id/base-path`）读取服务地址。
- `trading-cloud-provider`：`@RestController` 把 `trading-server` 的 `Service` 暴露为 `/remote/trading/**`。
- `trading-dubbo-api`：Dubbo 接口 + `Api` 适配实现。
- `trading-dubbo-provider`：Dubbo 服务实现。

### 3.5 `doc`
- `实体对象映射关系调整指南.md`：DTO/Entity/Req/Resp/Param/Sub 之间的 `@AutoMapper` 使用规范。

---

## 四、使用方式

### 4.1 构建与发布

```bash
# 清理并编译全部模块
./gradlew clean build

# 发布到本地 Maven 仓库
./gradlew publishToMavenLocal

# 发布到远程 Nexus（在 build.gradle 中已配置 NexusRepository）
./gradlew publish
```

> Windows 环境可直接使用 `gradlew.bat`。模块统一版本：`<latest>`。

### 4.2 单体应用集成（最简方式）

```groovy
dependencies {
    implementation 'com.mcst:trading-api:<latest>'
    implementation 'com.mcst:trading-server:<latest>'

    // 暴露 HTTP 接口（按端选择）
    implementation 'com.mcst:trading-prd:trading-prd-bms:<latest>'
    implementation 'com.mcst:trading-prd:trading-prd-client:<latest>'
}
```

`trading-server` 会通过 Spring Boot 自动装配把 `IMallTradeApi`、`IQuickTradeApi`、`ITradeCallbackApi` 等 Bean 注册到容器，Controller 可直接 `@Resource` 注入使用。

> Trading 模块依赖 Goods、Order、User、VIP、Payment 等模块，需同时引入相应依赖。

### 4.3 微服务集成（Spring Cloud）

**消费端：**

```groovy
dependencies {
    implementation 'com.mcst:trading-api:<latest>'
    implementation 'com.mcst:trading-remote:trading-cloud-api:<latest>'
}
```

```yaml
easyfk:
  config:
    remote:
      trading:
        service-id: trading-server     # 对应服务在注册中心的服务名
        base-path: /remote              # 可选，默认 /remote
```

**服务端：** 启动 `trading-server` 并加入 `trading-remote:trading-cloud-provider`，即可对外提供 `/remote/trading/**` 接口。

### 4.4 微服务集成（Apache Dubbo）

```groovy
// 消费端
dependencies {
    implementation 'com.mcst:trading-api:<latest>'
    implementation 'com.mcst:trading-remote:trading-dubbo-api:<latest>'
}

// 服务端
dependencies {
    implementation 'com.mcst:trading-server:<latest>'
    implementation 'com.mcst:trading-remote:trading-dubbo-provider:<latest>'
}
```

### 4.5 关键配置项

| 配置项 | 含义 | 默认值 |
| --- | --- | --- |
| `easyfk.config.trading.token.ttl-seconds` | tradeToken 有效期（秒） | `300` |
| `easyfk.config.trading.timeout.pay-minutes` | 待支付订单超时时间（分钟） | `15` |
| `easyfk.config.trading.mq.delay-topic` | 延时消息 Topic | `TRADE_DELAY_CANCEL` |
| `easyfk.config.remote.trading.service-id` | 远程调用目标服务名 | `trading-server` |
| `easyfk.config.remote.trading.base-path` | 远程调用基础路径 | `/remote` |

### 4.6 主要 REST 接口一览

| 端 | 路径 | 方法 | 说明 |
| --- | --- | --- | --- |
| Client | `/api/client/trade/preview` | POST | 预结算 |
| Client | `/api/client/trade/submit` | POST | 确认下单 |
| Client | `/api/client/trade/cancel` | POST | 取消待支付订单 |
| Client | `/api/client/trade/quick/recharge` | POST | 快捷充值 |
| Client | `/api/client/trade/quick/vip` | POST | VIP 开通 / 续费 |
| BMS | `/api/bms/trade/queryPage` | GET | 后台交易列表 |
| BMS | `/api/bms/trade/close` | POST | 后台关闭交易 |

> 接口均通过 Swagger OpenAPI 注解描述，可在启动后访问 `/swagger-ui.html` 查看完整文档。

---

## 五、扩展指引

- **新增业务字段**：在 `trading-api` 的 `Dto` 中新增字段 → 在 `Entity` 中同步（如有）→ 视情况更新 `Resp`、`Req`、`VO`。
- **新增交易类型**：在 `TradeTypeEnum` 中新增枚举 → 在 `IQuickTradeApi` / `IMallTradeApi` 中暴露对应方法 → 在 `trading-server` 中实现流程编排。
- **新增资源预占环节**：在 `flow/` 下的流程编排类中扩展预占与回滚步骤，注意保持顺序与回滚的对应关系。
- **新增业务接口**：在 `trading-api` 暴露方法 → 在 `trading-server` 的 `Service` 与 `ApiServer` 中实现 → 选择在 `trading-prd` 增加 Controller 或在 `trading-remote` 暴露远程能力。
- **国际化**：在 `trading-server/src/main/resources/i18n/` 下追加语言键值即可。

---

## 六、目录速览

```
trading
├── build.gradle                根构建脚本（统一版本、Java 21、Lombok、MapStruct Plus、RocketMQ、Redisson）
├── settings.gradle             多模块声明
├── gradle/, gradlew, gradlew.bat
├── trading-api/                接口契约
├── trading-server/             服务实现 + 单测
├── trading-prd/
│   ├── trading-prd-client/
│   └── trading-prd-bms/
├── trading-remote/
│   ├── trading-cloud-api/
│   ├── trading-cloud-provider/
│   ├── trading-dubbo-api/
│   └── trading-dubbo-provider/
└── doc/
```
