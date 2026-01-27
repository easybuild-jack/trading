package com.mcst.trading.server.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.IQuickTradeApi;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;
import com.mcst.trading.server.service.IQuickTradeService;
import jakarta.annotation.Resource;

/**
 * 快捷交易API实现类
 */
public class QuickTradeApiServerImpl implements IQuickTradeApi {

    @Resource
    private IQuickTradeService quickTradeService;

    @Override
    public QuickTradeResp submitQuickTrade(QuickTradeReq req) {
        return quickTradeService.submitQuickTrade(req);
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        return quickTradeService.paySuccessAction(paySuccessCallback);
    }

}
