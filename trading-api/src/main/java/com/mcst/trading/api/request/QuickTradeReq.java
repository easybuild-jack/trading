package com.mcst.trading.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 快捷交易请求
 * 用于会员充值、购买积分、余额充值等即时交易场景
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuickTradeReq implements Serializable {

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 第三方账号（微信openId等）
     */
    private String thirdAccount;

    /**
     * 交易类型: credit-购买积分 balance-充值余额 member-购买会员
     */
    private String tradeType;

    /**
     * 充值金额（元），整数
     */
    private Integer rechargeAmount;

    /**
     * VIP套餐ID
     */
    private String vipPlanId;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 产品数量
     */
    private Integer productCount;

    /**
     * 产品类型
     */
    private String productType;

}
