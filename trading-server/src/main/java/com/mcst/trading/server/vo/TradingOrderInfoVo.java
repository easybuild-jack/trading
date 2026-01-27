package com.mcst.trading.server.vo;

import java.io.Serializable;
import java.util.List;

import com.mcst.goods.api.dto.GoodsInfoDto;
import com.mcst.goods.api.dto.GoodsSkuDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 正在交易中的订单信息，用于缓存以便后续的业务操作
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradingOrderInfoVo implements Serializable {
    /**
     * 商品信息列表
     */
    private List<TradingGoodsVo> tradingGoodsVoList;

    /**
     * 订单金额信息
     */
    private TradingOrderAmountVo orderAmount;

}
