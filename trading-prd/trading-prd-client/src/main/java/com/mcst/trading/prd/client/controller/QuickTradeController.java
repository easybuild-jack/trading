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
import com.mcst.trading.prd.client.vo.BuyProduct;
import com.mcst.trading.prd.client.vo.RechangeValue;
import com.mcst.trading.prd.client.vo.UpgradeVip;
import com.mcst.easyfk.core.dto.response.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mcst.easyfk.core.builders.RRBuilder;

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
    @Operation(summary = "充值积分", description = "充值积分")
    @PostMapping("/rechange/credit")
    public ResponseResult<QuickTradeResp> buyCredit(@RequestBody @Valid RechangeValue rechangeValue) {
        QuickTradeReq req = QuickTradeReq.builder()
                .rechargeAmount(rechangeValue.getAmount())
                .tradeType(TradeTypeEnum.CREDIT.getCode())
                .build();
        return RRBuilder.buildSuccessBody(submit(req));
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
    @Operation(summary = "充值余额", description = "充值余额")
    @PostMapping("/rechange/balance")
    public ResponseResult<QuickTradeResp> rechargeBalance(@RequestBody @Valid RechangeValue rechangeValue) {
        QuickTradeReq req = QuickTradeReq.builder()
                .rechargeAmount(rechangeValue.getAmount())
                .tradeType(TradeTypeEnum.BALANCE.getCode())
                .build();
        return RRBuilder.buildSuccessBody(submit(req));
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
    @Operation(summary = "升级VIP", description = "升级VIP")
    @PostMapping("/upgrade/vip")
    public ResponseResult<QuickTradeResp> upgradeVip(@RequestBody @Valid UpgradeVip upgradeVip) {
        QuickTradeReq req = QuickTradeReq.builder()
                .vipPlanId(upgradeVip.getVipPlanId())
                .tradeType(TradeTypeEnum.MEMBER.getCode())
                .build();
        return RRBuilder.buildSuccessBody(submit(req));
    }

    /**
     * 购买产品
     * 快捷购买指定产品接口
     * 
     * @param buyProduct
     * @return 快捷交易响应数据      
     */
    @LoginResource
    @Operation(summary = "快捷购买指定产品接口", description = "快捷购买指定产品接口")
    @PostMapping("/buy/product")
    public ResponseResult<QuickTradeResp> buyProduct(@RequestBody @Valid BuyProduct buyProduct) {
        QuickTradeReq req = QuickTradeReq.builder()
                .productId(buyProduct.getProductId())
                .productCount(buyProduct.getProductCount())
                .productType(buyProduct.getProductType())
                .tradeType(TradeTypeEnum.PRODUCT.getCode())
                .build();
        return RRBuilder.buildSuccessBody(submit(req));
    }

    /**
     * 统一提交处理
     */
    private QuickTradeResp submit(QuickTradeReq req) {
        UserData userData = UserDataContext.getUserData();
        req.setUserId(userData.getUserId());
        req.setThirdAccount(userData.getThirdAccount());
        return quickTradeApi.submitQuickTrade(req);
    }

}
