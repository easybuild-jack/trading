package com.mcst.trading.remote;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 支付 Remote接口类
 */
@FeignClient(value = "${easyfk.config.remote.trading.service-id:server}", path = "${easyfk.config.remote.trading.base-path:/remote}/trading/callback")
public interface ITradeCallbackRemote {

    /**
     * 支付成功回调
     *
     * @param paySuccessCallback 支付成功回调参数对象
     */
    @PostMapping(value = "/paySuccessCallback")
    BaseResult<?> paySuccessCallback(@RequestBody PaySuccessCallbackVo paySuccessCallback);
}
