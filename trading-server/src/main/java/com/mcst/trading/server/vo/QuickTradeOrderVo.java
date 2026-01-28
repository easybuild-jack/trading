package com.mcst.trading.server.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class QuickTradeOrderVo implements Serializable {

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

    /**
     * VIP编码
     */
    private String vipCode;

    /**
     * VIP名称
     */
    private String vipName;

    /**
     * 支付金额
     * 最终需要支付的金额
     */
    private BigDecimal payAmount;


    /**
     * VIP 天数，-1表示永久
     */
    private Integer days;
}
