package com.mcst.trading.server.vo;

import java.io.Serializable;

import com.mcst.goods.api.dto.GoodsInfoDto;
import com.mcst.goods.api.dto.GoodsSkuDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradingGoodsVo implements Serializable {

    /**
     * 商品信息
     */
    private GoodsInfoDto goodsInfo;

    /**
     * 商品SKU信息
     */
    private GoodsSkuDto goodsSku;

    /**
     * 商品数量
     */
    private Integer count;
}
