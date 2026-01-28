package com.mcst.trading.prd.client.vo;

import lombok.Data;

@Data
public class UpgradeVip {

    /**
     * VIP套餐ID
     */
    @Schema(description = "VIP套餐ID")
    @NotBlack(message = "VIP套餐ID不能为空")
    private String vipPlanId;

}
