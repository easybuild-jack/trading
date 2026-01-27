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

import io.swagger.v3.oas.annotations.media.Schema;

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
     * 用户ID（由Controller注入）
     */
    @Schema(description = "用户ID（由Controller注入）", hidden = true)
    private String userId;

    /**
     * 第三方账号（微信openId等）
     */
    @Schema(description = "第三方账号（微信openId等）", hidden = true)
    private String thirdAccount;

    /**
     * 交易类型: credit-购买积分 balance-充值余额 member-购买会员
     */
    @Schema(description = "交易类型: credit-购买积分 balance-充值余额 member-购买会员")
    private String tradeType;

    /**
     * 充值金额（元），整数
     */
    @Schema(description = "充值金额（元），整数", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Min(value = 1, message = "充值金额必须大于等于1")
    private Integer rechargeAmount;

    /**
     * 会员等级编码
     */
    @Schema(description = "会员等级编码", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String vipCode;

    /**
     * 会员月数
     */
    @Schema(description = "会员月数", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Min(value = 1, message = "会员月数必须大于等于1")
    private Integer vipMonth;

    /**
     * 购买积分数量
     */
    @Schema(description = "购买积分数量", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Min(value = 1, message = "积分数量必须大于等于1")
    private Integer creditAmount;

    /**
     * 产品ID(积分套餐ID/会员套餐ID)
     */
    @Schema(description = "产品ID(积分套餐ID/会员套餐ID)", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String productId;

    /**
     * 产品数量
     */
    @Schema(description = "产品数量", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer productCount;

}
