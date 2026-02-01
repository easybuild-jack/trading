package com.mcst.trading.server.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class CalculateCouponAmountResultVo {

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 用户优惠券ID
     */
    private String userCouponId;


    /**
     * 优惠券名称
     */
    private String couponName;
}
