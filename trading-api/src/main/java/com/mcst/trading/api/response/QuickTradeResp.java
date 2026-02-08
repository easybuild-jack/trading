package com.mcst.trading.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 快捷交易响应
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "快捷交易响应")
public class QuickTradeResp implements Serializable {

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 支付状态: 0-待支付 2-已支付
     */
    @Schema(description = "支付状态: 0-待支付 2-已支付")
    private Integer payStatus;

}
