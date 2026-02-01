package com.mcst.trading.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "确认下单请求参数对象")
public class TradeSubmitReq extends TradePreviewReq {

    /**
     * 交易Token，用于交易校验
     */
    @Schema(description = "交易Token，用于交易校验", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "交易Token不能为空")
    private String tradeToken;


    @Schema(description = "第三方账户ID", hidden = true)
    private String thirdAccount;

    /**
     * 是否从购物车下单
     */
    @Schema(description = "是否从购物车下单", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Boolean fromCart;

    /**
     * 是否使用积分支付，为空表示不使用积分支付
     */
    @Schema(description = "是否使用积分支付", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Boolean useCredit;

    /**
     * 客户端类型,miniApp,app,pc
     */
    @Schema(description = "客户端类型,miniApp,app,pc")
    private String clientType;

}
