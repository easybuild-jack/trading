package com.mcst.trading.remote.provider.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.remote.ITradeCallbackRemote;
import com.mcst.trading.server.service.ITradeCallbackService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${easyfk.config.remote.trading.base-path:/remote}/trading/callback")
public class TradeCallbackRemoteImpl implements ITradeCallbackRemote {

    @Resource
    private ITradeCallbackService tradeCallbackService;

    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        return tradeCallbackService.paySuccessCallback(paySuccessCallback);
    }
}
