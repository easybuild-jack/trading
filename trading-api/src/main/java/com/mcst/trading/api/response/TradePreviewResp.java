package com.mcst.trading.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "下单预结算响应数据对象")
public class TradePreviewResp implements Serializable {

    /**
     * 交易Token，用于交易校验
     */
    @Schema(description = "交易Token，用于交易校验")
    private String tradeToken;

    /**
     * 商品金额
     */
    @Schema(description = "商品金额")
    private BigDecimal goodsAmount;

    /**
     * 运费金额
     */
    @Schema(description = "运费金额")
    private BigDecimal postageAmount;

    /**
     * 优惠金额
     */
    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    /**
     * 优惠后金额（总金额-优惠金额）
     */
    @Schema(description = "优惠后金额（总金额-优惠金额）")
    private BigDecimal discountAfterAmount;

    /**
     * 订单总金额
     */
    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    /**
     * 实际支付金额（优惠后金额+邮费金额），需要支付的金额
     */
    @Schema(description = "实际支付金额（优惠后金额+邮费金额），需要支付的金额")
    private BigDecimal actualPayAmount;

    /**
     * 可用积分
     */
    @Schema(description = "可用积分")
    private BigDecimal availableCredit;

}
