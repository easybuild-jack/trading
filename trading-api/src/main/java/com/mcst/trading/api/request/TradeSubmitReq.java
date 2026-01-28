package com.mcst.trading.api.request;

import com.mcst.trading.api.vo.TradeGoods;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "确认下单请求参数对象")
public class TradeSubmitReq implements Serializable {

    /**
     * 交易Token，用于交易校验
     */
    @Schema(description = "交易Token，用于交易校验", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "交易Token不能为空")
    private String tradeToken;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", hidden = true)
    private String userId;

    /**
     * 用户ID
     */
    @Schema(description = "用户第三方账号，例如微信的openId", hidden = true)
    private String thirdAccount;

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

    /**
     * 是否使用积分支付，为空表示不使用积分支付
     */
    @Schema(description = "是否使用积分支付", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Boolean useCredit;

    /**
     * 客户端类型,miniApp,app,pc
     */
    @Schema(description = "客户端类型,miniApp,app,pc")
    private String clientType;

}
