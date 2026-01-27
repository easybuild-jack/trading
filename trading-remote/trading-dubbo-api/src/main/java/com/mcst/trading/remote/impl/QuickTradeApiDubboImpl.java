package com.mcst.trading.remote.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.IQuickTradeApi;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;
import com.mcst.trading.remote.IQuickTradeRemote;
import org.apache.dubbo.config.annotation.DubboReference;

/**
 * 快捷交易API实现类（Dubbo调用方）
 */
public class QuickTradeApiDubboImpl implements IQuickTradeApi {

    @DubboReference
    private IQuickTradeRemote quickTradeRemote;

    @Override
    public QuickTradeResp submitQuickTrade(QuickTradeReq req) {
        return this.quickTradeRemote.submitQuickTrade(req);
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        return this.quickTradeRemote.paySuccessAction(paySuccessCallback);
    }
}
