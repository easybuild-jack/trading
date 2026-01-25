package com.mcst.trading.api;

import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.TradeCannelReq;

public interface ITradeApi {

    /**
     * 预结算订单
     *
     * @param req 预结算请求参数对象
     * @return 预结算响应数据对象
     */
    TradePreviewResp previewOrder(TradePreviewReq req);

    /**
     * 确认下单
     *
     * @param req 确认下单请求参数对象
     * @return 确认下单响应数据对象
     */
    TradeSubmitResp submitOrder(TradeSubmitReq req);

    /**
     * 取消待支付的订单
     *
     * @param req 取消交易请求参数对象
     * @return 通用响应结果
     */
    BaseResult<?> cannelOrderByWaitPay(TradeCannelReq req);

}
