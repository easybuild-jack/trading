package com.mcst.trading.remote.provider.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;
import com.mcst.trading.remote.IMallTradeRemote;
import com.mcst.trading.server.service.IMallTradeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${easyfk.config.remote.trading.base-path:/remote}/trading/mall")
public class MallTradeRemoteImpl implements IMallTradeRemote {

    @Resource
    private IMallTradeService mallTradeService;

    @Override
    public TradePreviewResp previewOrder(TradePreviewReq req) {
        return this.mallTradeService.previewOrder(req);
    }

    @Override
    public TradeSubmitResp submitOrder(TradeSubmitReq req) {
        return this.mallTradeService.submitOrder(req);
    }

    @Override
    public BaseResult<?> cannelOrderByWaitPay(TradeCannelReq req) {
        return this.mallTradeService.cannelOrderByWaitPay(req);
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        return this.mallTradeService.paySuccessAction(paySuccessCallback);
    }
}
