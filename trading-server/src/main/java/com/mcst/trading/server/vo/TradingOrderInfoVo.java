package com.mcst.trading.server.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 正在交易中的订单信息，用于缓存以便后续的业务操作
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradingOrderInfoVo implements Serializable {

    /**
     * 用户ID
     */
    private String userId;


    /**
     * 订单ID
     */
    private String orderId;


    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 用户优惠券信息列表
     */
    private List<String> userCouponIdList;
    /**
     * 商品信息列表
     */
    private List<TradingGoodsVo> tradingGoodsVoList;

    /**
     * 订单金额信息
     */
    private TradingOrderAmountVo orderAmount;


    /**
     * 交易类型 MALL-商城订单 POINTS-积分充值 BALANCE-余额充值 MEMBER-会员续费
     */
    private String tradeType;


}
