package com.mcst.trading.server.service;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;

/**
 * 交易回调服务
 * </p>
 */
public interface ITradeCallbackService {
    /**
     * 支付成功回调
     *
     * @param paySuccessCallback 支付成功回调参数对象
     */
    BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback);
}
