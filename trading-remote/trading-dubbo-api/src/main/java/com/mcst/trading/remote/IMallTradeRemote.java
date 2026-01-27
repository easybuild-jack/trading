package com.mcst.trading.remote;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;

/**
 * 商城交易 Dubbo Remote接口类
 */
public interface IMallTradeRemote {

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

    /**
     * 支付成功回调,处理商城订单的回调
     *
     * @param paySuccessCallback 支付成功回调参数对象
     */
    BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback);

}
