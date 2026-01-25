package com.mcst.trading.api.request;

import java.io.Serializable;
import java.util.List;

import com.mcst.trading.api.vo.TradeGoods;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "取消交易请求参数对象")
public class TradeCannelReq implements Serializable {

    /**
     * 订单号
     */
    @Schema(description = "订单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    /**
     * 取消原因
     */
    @Schema(description = "取消原因", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String cancelReason;

    /**
     * 取消原因类型（1用户主动取消 2支付超时 3库存不足 4价格变动 5系统取消 6商家取消 99其他）
     */
    @Schema(description = "取消原因类型（1用户主动取消 2支付超时 3库存不足 4价格变动 5系统取消 6商家取消 99其他）")
    private Integer cancelReasonType;

}
