package com.mcst.trading.api;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;

/**
 * 交易回调接口,用于接收第三方支付回调
 */
public interface ITradeCallbackApi {

    /**
     * 支付成功回调
     *
     * @param paySuccessCallback 支付成功回调参数对象
     */
    BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback);

}
