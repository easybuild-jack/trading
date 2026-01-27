package com.mcst.trading.server.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.IMallTradeApi;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;
import com.mcst.trading.server.service.IMallTradeService;
import jakarta.annotation.Resource;

public class MallTradeApiServerImpl implements IMallTradeApi {

    @Resource
    private IMallTradeService mallTradeService;

    @Override
    public TradePreviewResp previewOrder(TradePreviewReq req) {
        return mallTradeService.previewOrder(req);
    }

    @Override
    public TradeSubmitResp submitOrder(TradeSubmitReq req) {
        return mallTradeService.submitOrder(req);
    }

    @Override
    public BaseResult<?> cannelOrderByWaitPay(TradeCannelReq req) {
        return mallTradeService.cannelOrderByWaitPay(req);
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        return mallTradeService.paySuccessAction(paySuccessCallback);
    }
}
