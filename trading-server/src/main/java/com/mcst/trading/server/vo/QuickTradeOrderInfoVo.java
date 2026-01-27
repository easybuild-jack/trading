package com.mcst.trading.server.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 快捷交易订单信息，用于缓存以便后续的回调业务处理
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuickTradeOrderInfoVo implements Serializable {

    /**
     * 用户ID（由Controller注入）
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
     * 会员等级编码
     */
    private String vipCode;

    /**
     * 会员月数
     */
    private Integer vipMonth;

    /**
     * 购买积分数量
     */
    private Integer creditAmount;

    /**
     * 产品ID(积分套餐ID/会员套餐ID)
     */
    private String productId;

    /**
     * 产品数量
     */

    private Integer productCount;

}
