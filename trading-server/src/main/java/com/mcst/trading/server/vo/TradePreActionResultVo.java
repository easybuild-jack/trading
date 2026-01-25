package com.mcst.trading.server.vo;

import com.mcst.user.api.dto.UserAddressDto;
import com.mcst.user.api.response.UserInfoResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradePreActionResultVo {

    /**
     * 用户信息
     */
    private UserInfoResp userInfo;
    /**
     * 用户地址
     */
    private UserAddressDto userAddress;
    /**
     * 订单金额信息
     */
    private TradingOrderAmountVo orderAmount;

    /**
     * 可用信用额度
     */
    private BigDecimal availableCredit;

    /**
     * 商品信息列表
     */
    private List<TradingGoodsVo> tradingGoodsVoList;
}
