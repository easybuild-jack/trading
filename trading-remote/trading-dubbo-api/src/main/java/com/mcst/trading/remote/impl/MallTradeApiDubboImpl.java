package com.mcst.trading.remote.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.IMallTradeApi;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;
import com.mcst.trading.remote.IMallTradeRemote;
import org.apache.dubbo.config.annotation.DubboReference;

public class MallTradeApiDubboImpl implements IMallTradeApi {

    @DubboReference
    private IMallTradeRemote mallTradeRemote;

    @Override
    public TradePreviewResp previewOrder(TradePreviewReq req) {
        return this.mallTradeRemote.previewOrder(req);
    }

    @Override
    public TradeSubmitResp submitOrder(TradeSubmitReq req) {
        return this.mallTradeRemote.submitOrder(req);
    }

    @Override
    public BaseResult<?> cannelOrderByWaitPay(TradeCannelReq req) {
        return this.mallTradeRemote.cannelOrderByWaitPay(req);
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        return this.mallTradeRemote.paySuccessAction(paySuccessCallback);
    }
}
