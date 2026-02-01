package com.mcst.trading.server.constance;

import java.time.Duration;

/**
 * 交易模块缓存常量定义
 */
public final class TradingConstance {

    private TradingConstance() {
    }

    // ==================== 缓存命名空间 ====================

    /**
     * 交易缓存命名空间
     */
    public static final String TRADE_CACHE_NAMESPACE = "Trading";

    // ==================== 缓存Key前缀 ====================

    /**
     * 商城交易Token前缀
     */
    public static final String TRADE_MALL_TOKEN_PREFIX = "MallToken:";

    /**
     * 商城订单缓存前缀
     */
    public static final String TRADE_MALL_ORDER_PREFIX = "MallOrder:";

    /**
     * 快捷交易订单缓存前缀
     */
    public static final String QUICK_ORDER_PREFIX = "QuickOrder:";

    // ==================== 缓存超时时间 ====================

    /**
     * 交易Token缓存超时时间（5分钟）
     * 用于防重复提交
     */
    public static final Duration TOKEN_CACHE_TIMEOUT = Duration.ofMinutes(5);

    /**
     * 订单信息缓存超时时间（35分钟）
     * 用于缓存待支付订单信息，供支付回调时使用
     */
    public static final Duration ORDER_INFO_CACHE_TIMEOUT = Duration.ofMinutes(35);

    /**
     * 预支付信息缓存超时时间（5分钟）
     * 用于缓存预支付信息，供支付服务读取
     */
    public static final Duration PRE_PAYMENT_CACHE_TIMEOUT = Duration.ofMinutes(5);

    /**
     * 金额与积分的比例，默认1:1
     */
    public static final Integer AMOUNT_TO_CREDIT_RATIO = 1;

    // ==================== MQ消息常量 ====================

    /**
     * 交易消息主题
     */
    public static final String TRADE_TOPIC = "TRADE_TOPIC";

    /**
     * 订单超时关闭消息Tag
     */
    public static final String TRADE_TAG_ORDER_TIMEOUT = "order_timeout_close";

    /**
     * 订单超时关闭消费者组
     */
    public static final String TRADE_ORDER_TIMEOUT_CONSUMER_GROUP = "trade-order-timeout-consumer-group";

    /**
     * 订单超时延迟时间（30分钟，单位：毫秒）
     */
    public static final Long ORDER_TIMEOUT_DELAY_MS = 30 * 60 * 1000L;

}
