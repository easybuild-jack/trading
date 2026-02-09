package com.mcst.trading.remote.provider.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;
import com.mcst.trading.remote.IQuickTradeRemote;
import com.mcst.trading.server.service.IQuickTradeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 快捷交易Remote实现类（Spring Cloud提供方）
 */
@RestController
@RequestMapping("${easyfk.config.remote.trading.base-path:/remote}/trading/quick")
public class QuickTradeRemoteImpl implements IQuickTradeRemote {

    @Resource
    private IQuickTradeService quickTradeService;

    @Override
    public QuickTradeResp submitQuickTrade(QuickTradeReq req) {
        return this.quickTradeService.submitQuickTrade(req);
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        return this.quickTradeService.paySuccessAction(paySuccessCallback);
    }
}
