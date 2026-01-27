package com.mcst.trading.prd.client.controller;

import com.mcst.common.enums.trade.TradeTypeEnum;
import com.mcst.easyfk.authority.annotation.LoginResource;
import com.mcst.easyfk.core.builders.BRBuilder;
import com.mcst.easyfk.core.context.UserDataContext;
import com.mcst.easyfk.core.dto.login.UserData;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.trading.api.IQuickTradeApi;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 快捷交易接口
 * <p>
 * 提供给客户端（小程序、APP、PC）的快捷交易相关接口
 * 包括：购买积分、充值余额、购买会员等
 * </p>
 */
@Tag(name = "快捷交易接口")
@RestController
@RequestMapping("/api/trade/quick")
public class QuickTradeController {

    @Resource
    private IQuickTradeApi quickTradeApi;

    /**
     * 购买积分
     * <p>
     * 用户购买积分时调用，返回订单号用于支付
     * </p>
     *
     * @param req 快捷交易请求参数
     * @return 快捷交易响应数据
     */
    @LoginResource
    @Operation(summary = "购买积分", description = "用户购买积分，返回订单号用于支付（功能暂未开放）")
    @PostMapping("/credit")
    public BaseResult<QuickTradeResp> buyCredit(@RequestBody @Valid QuickTradeReq req) {
        req.setTradeType(TradeTypeEnum.CREDIT.getCode());
        return submit(req);
    }

    /**
     * 充值余额
     * <p>
     * 用户充值余额时调用，返回订单号用于支付
     * </p>
     *
     * @param req 快捷交易请求参数
     * @return 快捷交易响应数据
     */
    @LoginResource
    @Operation(summary = "充值余额", description = "用户充值余额，返回订单号用于支付")
    @PostMapping("/balance")
    public BaseResult<QuickTradeResp> rechargeBalance(@RequestBody @Valid QuickTradeReq req) {
        req.setTradeType(TradeTypeEnum.BALANCE.getCode());
        return submit(req);
    }

    /**
     * 购买会员
     * <p>
     * 用户购买/续费会员时调用，返回订单号用于支付
     * </p>
     *
     * @param req 快捷交易请求参数
     * @return 快捷交易响应数据
     */
    @LoginResource
    @Operation(summary = "购买会员", description = "用户购买/续费会员，返回订单号用于支付")
    @PostMapping("/member")
    public BaseResult<QuickTradeResp> buyMember(@RequestBody @Valid QuickTradeReq req) {
        req.setTradeType(TradeTypeEnum.MEMBER.getCode());
        return submit(req);
    }

    /**
     * 通用快捷交易提交
     * <p>
     * 通用接口，需要在请求参数中指定交易类型
     * </p>
     *
     * @param req 快捷交易请求参数
     * @return 快捷交易响应数据
     */
    @LoginResource
    @Operation(summary = "购买产品", description = "用户购买产品，返回订单号用于支付")
    @PostMapping("/product")
    public BaseResult<QuickTradeResp> buyProduct(@RequestBody @Valid QuickTradeReq req) {
        req.setTradeType(TradeTypeEnum.PRODUCT.getCode());
        return submit(req);
    }

    /**
     * 统一提交处理
     */
    private BaseResult<QuickTradeResp> submit(QuickTradeReq req) {
        UserData userData = UserDataContext.getUserData();
        req.setUserId(userData.getUserId());
        req.setThirdAccount(userData.getThirdAccount());
        QuickTradeResp resp = quickTradeApi.submitQuickTrade(req);
        return BRBuilder.successResult(resp);
    }

}
