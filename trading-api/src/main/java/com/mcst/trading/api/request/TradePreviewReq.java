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
@Schema(description = "下单预结算请求数据对象")
public class TradePreviewReq implements Serializable {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", hidden = true)
    private String userId;

    /**
     * 单个下单
     */
    @Schema(description = "单个下单", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private TradeGoods goods;

    /**
     * 批量下单
     */
    @Schema(description = "批量下单", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<TradeGoods> goodsList;

    /**
     * 收货地址ID
     */
    @Schema(description = "收货地址ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String addressId;

    /**
     * 提货地点ID
     */
    @Schema(description = "提货地点ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String pickupLocationId;

    /**
     * 货柜ID
     */
    @Schema(description = "货柜ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String containerId;

    /**
     * 优惠券ID列表
     */
    @Schema(description = "用户优惠券ID列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<String> userCouponIdList;

}
