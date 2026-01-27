package com.mcst.trading.remote;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 快捷交易 Remote接口类（Spring Cloud Feign）
 */
@FeignClient(value = "${easyfk.config.remote.trading.service-id:server}", path = "${easyfk.config.remote.trading.base-path:/remote}/trading/quick")
public interface IQuickTradeRemote {

    /**
     * 提交快捷交易
     *
     * @param req 快捷交易请求参数
     * @return 快捷交易响应
     */
    @PostMapping(value = "/submitQuickTrade")
    QuickTradeResp submitQuickTrade(@RequestBody QuickTradeReq req);

    /**
     * 支付成功回调处理
     *
     * @param paySuccessCallback 支付成功回调参数
     * @return 处理结果
     */
    @PostMapping(value = "/paySuccessAction")
    BaseResult<?> paySuccessAction(@RequestBody PaySuccessCallbackVo paySuccessCallback);

}
