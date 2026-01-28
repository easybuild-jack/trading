package com.mcst.trading.prd.client.controller;

import com.mcst.easyfk.authority.annotation.LoginResource;
import com.mcst.easyfk.core.builders.BRBuilder;
import com.mcst.easyfk.core.context.UserDataContext;
import com.mcst.easyfk.core.dto.login.UserData;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.IMallTradeApi;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import java.util.EmptyStackException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城交易接口
 * <p>
 * 提供给客户端（小程序、APP、PC）的交易相关接口
 * </p>
 */
@Tag(name = "商城交易接口")
@RestController
@RequestMapping("/api/trade/mall")
public class MallTradeController {

    @Resource
    private IMallTradeApi tradeApi;

    /**
     * 预下单（预结算）
     * <p>
     * 用户点击结算时调用，返回订单金额信息和交易Token
     * </p>
     *
     * @param req 预结算请求参数
     * @return 预结算响应数据
     */
    @LoginResource
    @Operation(summary = "预下单", description = "用户点击结算时调用，返回订单金额信息和交易Token")
    @PostMapping("/preview")
    public BaseResult<TradePreviewResp> previewOrder(@RequestBody @Valid TradePreviewReq req) {
        UserData userData = UserDataContext.getUserData();
        req.setUserId(userData.getUserId());
        TradePreviewResp resp = tradeApi.previewOrder(req);
        return BRBuilder.successResult(resp);
    }

    /**
     * 确认下单
     * <p>
     * 用户确认订单信息后调用，创建订单并返回订单号
     * </p>
     *
     * @param req 确认下单请求参数
     * @return 确认下单响应数据
     */
    @LoginResource
    @Operation(summary = "确认下单", description = "用户确认订单信息后调用，创建订单并返回订单号")
    @PostMapping("/submit")
    public BaseResult<TradeSubmitResp> submitOrder(@RequestBody @Valid TradeSubmitReq req) {
        UserData userData = UserDataContext.getUserData();
        req.setUserId(userData.getUserId());
        req.setThirdAccount(userData.getThirdAccount());
        TradeSubmitResp resp = tradeApi.submitOrder(req);
        return BRBuilder.successResult(resp);
    }

    /**
     * 取消订单
     * <p>
     * 用户取消待支付的订单时调用
     * </p>
     *
     * @param req 取消订单请求参数
     * @return 操作结果
     */
    @LoginResource
    @Operation(summary = "取消订单", description = "用户取消待支付的订单")
    @PostMapping("/cancel")
    public BaseResult<?> cancelOrder(@RequestBody @Valid TradeCannelReq req) {
        UserData userData = UserDataContext.getUserData();
        req.setUserId(userData.getUserId());
        return tradeApi.cannelOrderByWaitPay(req);
    }

}
