package com.mcst.trading.prd.client.vo;

import lombok.Data;

@Data
public class BuyProduct {

    /**
     * 产品ID
     */
    @Schema(description = "产品ID")
    @NotBlack(message = "产品ID不能为空")
    private String productId;

    /**
     * 产品数量
     */
    @Schema(description = "产品数量")
    private Integer productCount;

    /**
     * 产品类型
     */
    @Schema(description = "产品类型")
    private String productType;

}
