package com.mcst.trading.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 快捷交易响应
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuickTradeResp implements Serializable {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 支付状态: 0-待支付 2-已支付
     */
    private Integer payStatus;

}
