package com.mcst.trading.api.request;

import com.mcst.trading.api.vo.TradeGoods;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "下单预结算请求数据对象")
public class TradePreviewReq implements Serializable {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", hidden = true)
    protected String userId;
    /**
     * 用户手机号
     */
    @Schema(description = "用户手机号", hidden = true)
    protected String userPhone;
    /**
     * 用户名
     */
    @Schema(description = "用户名", hidden = true)
    protected String userName;

    /**
     * 用户第三方账号
     */
    @Schema(description = "用户第三方账号", hidden = true)
    protected String userThirdAccount;

    /**
     * 单个下单
     * 单商品下单，批量商品下单，购物车下单，只能选择一种下单方式
     */
    @Schema(description = "单个下单", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected TradeGoods goods;

    /**
     * 批量商品下单
     * 单商品下单，批量商品下单，购物车下单，只能选择一种下单方式
     */
    @Schema(description = "批量下单", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected List<TradeGoods> goodsList;

    /**
     * 购物车下单
     * 单商品下单，批量商品下单，购物车下单，只能选择一种下单方式
     */
    @Schema(description = "购物车项ID列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected List<String> cartItemIds;

    /**
     * 收货地址ID
     */
    @Schema(description = "收货地址ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected String addressId;

    /**
     * 提货地点ID
     */
    @Schema(description = "提货地点ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected String pickupLocationId;

    /**
     * 提货地点ID
     */
    @Schema(description = "提货地点名称", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected String pickupLocationName;

    /**
     * 货柜ID
     */
    @Schema(description = "货柜ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected String containerId;


    /**
     * 货柜ID
     */
    @Schema(description = "货柜ID", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected String containerName;

    /**
     * 优惠券ID列表
     */
    @Schema(description = "用户优惠券ID列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    protected List<String> userCouponIdList;

}
