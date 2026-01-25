package com.mcst.trading.server.vo;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradingOrderAmountVo implements Serializable {

    /**
     * 商品金额
     */
    private BigDecimal goodsAmount;

    /**
     * 运费金额
     */
    private BigDecimal postageAmount;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 优惠后金额（总金额-优惠金额）
     */
    private BigDecimal discountAfterAmount;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 实际支付金额（优惠后金额+邮费金额），需要支付的金额
     */
    private BigDecimal actualPayAmount;
}
