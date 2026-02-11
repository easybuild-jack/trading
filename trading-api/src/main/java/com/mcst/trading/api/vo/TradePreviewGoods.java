package com.mcst.trading.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "预下单商品数据对象")
public class TradePreviewGoods implements Serializable {

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String goodsName;

    /**
     * 商品SKU 名称
     */
    @Schema(description = "商品SKU 名称")
    private String goodsSkuName;

    /**
     * 商品封面图片
     */
    @Schema(description = "商品封面图片")
    private String coverImg;

    /**
     * 商品数量
     */
    @Schema(description = "商品数量")
    private Integer count;

    /**
     * 商品销售价格
     */
    @Schema(description = "商品销售价格")
    private BigDecimal salePrice;

    /**
     * 商品金额小计
     */
    @Schema(description = "商品金额小计")
    private BigDecimal totalPrice;

}
