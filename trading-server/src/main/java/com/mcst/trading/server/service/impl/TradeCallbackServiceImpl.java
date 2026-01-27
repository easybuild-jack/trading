package com.mcst.trading.server.service.impl;

import com.mcst.common.enums.trade.TradeTypeEnum;
import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.server.service.IMallTradeService;
import com.mcst.trading.server.service.IQuickTradeService;
import com.mcst.trading.server.service.ITradeCallbackService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class TradeCallbackServiceImpl implements ITradeCallbackService {

    @Resource
    private IMallTradeService mallTradeService;

    @Resource
    private IQuickTradeService quickTradeService;

    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        String tradeType = Optional.ofNullable(paySuccessCallback.getTradeType()).orElse(TradeTypeEnum.MALL.getCode());
        log.info("支付成功回调: orderNo={}, tradeType={}", paySuccessCallback.getOrderNo(), tradeType);
        // 商城订单
        if (TradeTypeEnum.MALL.getCode().equals(tradeType)) {
            return mallTradeService.paySuccessAction(paySuccessCallback);
        }
        return quickTradeService.paySuccessAction(paySuccessCallback);
    }
}
