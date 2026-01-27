package com.mcst.trading.server.service;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;

/**
 * 快捷交易服务接口
 * 用于会员充值、购买积分、余额充值等即时交易场景
 */
public interface IQuickTradeService {

    /**
     * 提交快捷交易
     *
     * @param req 快捷交易请求参数
     * @return 快捷交易响应
     */
    QuickTradeResp submitQuickTrade(QuickTradeReq req);

    /**
     * 支付成功回调处理
     *
     * @param paySuccessCallback 支付成功回调参数
     * @return 处理结果
     */
    BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback);

}
