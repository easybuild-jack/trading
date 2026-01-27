package com.mcst.trading.remote;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;

/**
 * 交易回调 Dubbo Remote接口类
 */
public interface ITradeCallbackRemote {

    /**
     * 支付成功回调
     *
     * @param paySuccessCallback 支付成功回调参数对象
     */
    BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback);
}
