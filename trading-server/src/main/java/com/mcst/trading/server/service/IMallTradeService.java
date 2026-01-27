package com.mcst.trading.server.service;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;

/**
 * 商城交易聚合服务
 * <p>
 * 职责：
 * <ul>
 *     <li>交易流程编排（预结算、下单、支付路由）</li>
 *     <li>协调商品、订单、优惠券、用户、支付等基础服务</li>
 *     <li>保证交易一致性（幂等、分布式事务协调）</li>
 * </ul>
 * </p>
 */
public interface IMallTradeService {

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
     * 支付成功业务处理
     *
     * @param paySuccessCallback 支付成功业务处理
     */
    BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback);
}
