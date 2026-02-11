package com.mcst.trading.server.service.impl;

import com.mcst.easyfk.core.utils.common.EmptyUtil;
import com.mcst.easyfk.mq.common.message.CommonMessage;
import com.mcst.easyfk.mq.rocket.producer.RocketProducer;
import com.mcst.goods.api.ICartItemApi;
import com.mcst.goods.api.request.OrderCleanCart;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;

import java.util.List;

import static com.mcst.trading.server.constance.TradingConstance.*;

@Slf4j
public class TradeAssistService {

    @Resource
    private ICartItemApi cartItemApi;

    @Resource
    @Lazy
    private RocketProducer rocketProducer;

    /**
     * 下单成功后清空购物车
     *
     * @param cartItemIds 购物车商品ID列表
     */
    @Async("asyncTaskExecutor")
    public void clearCart(List<String> cartItemIds) {
        if (EmptyUtil.isEmpty(cartItemIds)) {
            return;
        }
        OrderCleanCart orderCleanCart = OrderCleanCart.builder().cartItemIds(cartItemIds).build();
        cartItemApi.orderCleanCart(orderCleanCart);
    }


    /**
     * 发送延时关单消息
     * 下单成功后发送延时消息，超时未支付自动取消订单
     *
     * @param orderNo 订单号
     */
    public void sendDelayCloseOrderMQ(String orderNo) {
        if (EmptyUtil.isEmpty(orderNo)) {
            log.warn("发送延时关单消息失败，订单号为空");
            return;
        }
        if (null == rocketProducer) {
            log.warn("RocketMq 未配置，请检查！");
            return;
        }
        try {
            CommonMessage<String> message = new CommonMessage<>();
            message.setTopic(TRADE_TOPIC);
            message.setTags(TRADE_TAG_ORDER_TIMEOUT);
            message.setMessageKey(orderNo);
            message.setData(orderNo);
            message.setDelayTime(ORDER_TIMEOUT_DELAY_MS);
            rocketProducer.asyncSendMessage(message);
            log.info("发送延时关单消息成功，orderNo={}, delayTime={}ms", orderNo, ORDER_TIMEOUT_DELAY_MS);
        } catch (Exception e) {
            log.error("发送延时关单消息失败，orderNo={}", orderNo, e);
        }
    }
}
