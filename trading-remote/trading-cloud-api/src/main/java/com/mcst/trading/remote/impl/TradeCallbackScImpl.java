package com.mcst.trading.remote.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.ITradeCallbackApi;
import com.mcst.trading.remote.ITradeCallbackRemote;
import jakarta.annotation.Resource;

public class TradeCallbackScImpl implements ITradeCallbackApi {

    @Resource
    private ITradeCallbackRemote tradeCallbackRemote;

    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        return tradeCallbackRemote.paySuccessCallback(paySuccessCallback);
    }
}
