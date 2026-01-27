package com.mcst.trading.server.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.ITradeCallbackApi;
import com.mcst.trading.server.service.ITradeCallbackService;
import jakarta.annotation.Resource;

public class TradeCallbackApiServerImpl implements ITradeCallbackApi {

    @Resource
    private ITradeCallbackService tradeCallbackService;

    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        return tradeCallbackService.paySuccessCallback(paySuccessCallback);
    }
}
