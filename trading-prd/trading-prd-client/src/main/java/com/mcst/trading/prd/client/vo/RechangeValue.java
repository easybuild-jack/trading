package com.mcst.trading.prd.client.vo;

import lombok.Data;

@Data
public class RechangeValue {

    /**
     * 充值金额
     */
    @Schema(description = "充值金额")
    @NotNull(message = "充值金额不能为空")
    @Min(value = 1, message = "充值金额必须大于0")
    private Integer amount;

}
