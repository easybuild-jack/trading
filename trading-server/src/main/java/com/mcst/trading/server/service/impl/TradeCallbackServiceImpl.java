package com.mcst.trading.server.service.impl;

import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.server.service.ITradeCallbackService;

public class TradeCallbackServiceImpl implements ITradeCallbackService {


    @Override
    public BaseResult<?> paySuccessCallback(PaySuccessCallbackVo paySuccessCallback) {
        return null;
    }
}
