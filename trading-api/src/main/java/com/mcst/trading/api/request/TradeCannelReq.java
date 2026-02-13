package com.mcst.trading.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "取消交易请求参数对象")
public class TradeCannelReq implements Serializable {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", hidden = true)
    private String userId;

    /**
     * 订单ID
     */
    @Schema(description = "订单ID，可选，用户页面手动取消")
    private String orderId;

    /**
     * 取消原因
     */
    @Schema(description = "取消原因", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String cancelReason;

}
