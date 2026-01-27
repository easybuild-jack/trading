package com.mcst.trading.remote.provider.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.remote.ITradeCallbackRemote;
import com.mcst.trading.server.service.ITradeCallbackService;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;

@DubboService
public class TradeCallbackRemoteImpl implements ITradeCallbackRemote {

    @Resource
    private ITradeCallbackService tradeCallbackService;

    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        return tradeCallbackService.paySuccessCallback(paySuccessCallback);
    }
}
