package com.mcst.trading.server.service.impl;

import com.mcst.common.enums.trade.TradeTypeEnum;
import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.builders.BRBuilder;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.server.service.IMallTradeService;
import com.mcst.trading.server.service.ITradeCallbackService;
import jakarta.annotation.Resource;

import java.util.Optional;

public class TradeCallbackServiceImpl implements ITradeCallbackService {

    @Resource
    private IMallTradeService mallTradeService;

    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        String tradeType = Optional.ofNullable(paySuccessCallback.getTradeType()).orElse(TradeTypeEnum.MALL.getCode());
        if (TradeTypeEnum.MALL.getCode().equals(tradeType)) {
            return mallTradeService.paySuccessAction(paySuccessCallback);
        }
        return BRBuilder.successResult();
    }
}
