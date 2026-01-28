package com.mcst.trading.prd.client.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpgradeVip {

    /**
     * VIP套餐ID
     */
    @Schema(description = "VIP套餐ID")
    @NotBlank(message = "VIP套餐ID不能为空")
    private String vipPlanId;

}
