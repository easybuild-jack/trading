package com.mcst.trading.api.response;

import java.io.Serializable;
import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "确认下单响应数据对象")
public class TradeSubmitResp implements Serializable {

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 支付状态,支付状态 0：待支付，2：已支付
     */
    @Schema(description = "支付状态,支付状态 0：待支付，2：已支付")
    private Integer payStatus;


}
