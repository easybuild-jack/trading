package com.mcst.trading.server.customer;

import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.easyfk.core.utils.common.EmptyUtil;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.server.service.IMallTradeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import static com.mcst.trading.server.constance.TradingConstance.*;

/**
 * 订单超时关闭消息消费者
 * 消费延时消息，自动取消超时未支付的订单
 */
@Slf4j
@RocketMQMessageListener(topic = TRADE_TOPIC, consumerGroup = TRADE_ORDER_TIMEOUT_CONSUMER_GROUP, selectorExpression = TRADE_TAG_ORDER_TIMEOUT)
public class OrderTimeoutCloseConsumer implements RocketMQListener<String> {

    @Resource
    private IMallTradeService mallTradeService;

    @Override
    public void onMessage(String orderNo) {
        if (EmptyUtil.isEmpty(orderNo)) {
            log.warn("收到订单超时关闭消息，但订单号为空");
            return;
        }
        log.debug("收到订单超时关闭消息，orderNo={}", orderNo);
        try {
            // 构建取消订单请求
            TradeCannelReq cancelReq = TradeCannelReq.builder().orderNo(orderNo).cancelReason("订单超时未支付，系统自动取消").build();
            // 调用取消订单方法
            BaseResult<?> result = mallTradeService.cannelOrderByWaitPay(cancelReq);
            if (result.getSuccess()) {
                log.debug("订单超时自动取消成功，orderNo={}", orderNo);
            } else {
                log.warn("订单超时自动取消失败，orderNo={}, msg={}", orderNo, result.getMsg());
            }
        } catch (Exception e) {
            log.error("处理订单超时关闭消息异常，orderNo={}", orderNo, e);
        }
    }
}
