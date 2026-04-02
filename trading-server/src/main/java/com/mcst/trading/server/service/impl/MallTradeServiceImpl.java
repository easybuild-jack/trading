package com.mcst.trading.server.service.impl;

import cn.hutool.core.util.IdUtil;
import com.mcst.common.enums.base.ClientTypeEnum;
import com.mcst.common.enums.order.DispatchTypeEnum;
import com.mcst.common.enums.order.OrderSourceEnum;
import com.mcst.common.enums.order.OrderTypeEnum;
import com.mcst.common.enums.pay.PayStatusEnum;
import com.mcst.common.enums.pay.PayTypeEnum;
import com.mcst.common.enums.trade.TradeTypeEnum;
import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.common.vo.payment.PrePaymentVo;
import com.mcst.easyfk.cache.api.ICacheService;
import com.mcst.easyfk.core.builders.BEBuilder;
import com.mcst.easyfk.core.builders.BRBuilder;
import com.mcst.easyfk.core.dto.request.SearchRequest;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.easyfk.core.utils.common.EmptyUtil;
import com.mcst.easyfk.core.utils.common.OrderNoUtil;
import com.mcst.goods.api.ICartItemApi;
import com.mcst.goods.api.IGoodsInfoApi;
import com.mcst.goods.api.dto.GoodsInfoDto;
import com.mcst.goods.api.dto.GoodsSkuDto;
import com.mcst.goods.api.request.CartItemReq;
import com.mcst.goods.api.response.CartItemResp;
import com.mcst.goods.api.vo.GoodsStockVo;
import com.mcst.goods.api.vo.OrderGoodsStockOptVo;
import com.mcst.order.api.IOrderInfoApi;
import com.mcst.order.api.dto.OrderAmountDto;
import com.mcst.order.api.dto.OrderGoodsDto;
import com.mcst.order.api.request.*;
import com.mcst.order.api.response.CreateOrderResp;
import com.mcst.order.api.response.OrderFullDetailResp;
import com.mcst.trading.api.request.TradeCannelReq;
import com.mcst.trading.api.request.TradePreviewReq;
import com.mcst.trading.api.request.TradeSubmitReq;
import com.mcst.trading.api.response.TradePreviewResp;
import com.mcst.trading.api.response.TradeSubmitResp;
import com.mcst.trading.api.vo.TradeGoods;
import com.mcst.trading.api.vo.TradePreviewGoods;
import com.mcst.trading.server.service.IMallTradeService;
import com.mcst.trading.server.vo.*;
import com.mcst.user.api.IUserAddressApi;
import com.mcst.user.api.IUserValueApi;
import com.mcst.user.api.dto.UserAddressDto;
import com.mcst.user.api.dto.UserValueDto;
import com.mcst.user.api.request.UserValueChangeReq;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.mcst.common.constance.pay.PayConstance.PAYMENT_CACHE_NAMESPACE;
import static com.mcst.common.constance.pay.PayConstance.PAYMENT_ORDER_INFO_PREFIX;
import static com.mcst.trading.server.constance.TradingConstance.*;

/**
 * 交易聚合服务 - 实现类
 */
@Slf4j
public class MallTradeServiceImpl implements IMallTradeService {

    @Value("${trade.isMock:false}")
    private boolean isMack;

    @Resource
    private IGoodsInfoApi goodsInfoApi;
    @Resource
    private ICartItemApi cartItemApi;

    @Resource
    private IOrderInfoApi orderInfoApi;

    @Resource
    private IUserValueApi userValueApi;

    @Resource
    private ICacheService cacheService;

    @Resource
    private IUserAddressApi userAddressApi;

    @Resource
    private TradeAssistService tradeAssistService;

    @Override
    public TradePreviewResp previewOrder(TradePreviewReq req) {
        TradePreActionResultVo tradePreActionResultVo = tradePreAction(req, false);
        //构建预览商品信息
        List<TradePreviewGoods> tradePreviewGoodsList = new ArrayList<>();
        AtomicInteger totalGoodsCount = new AtomicInteger();
        if (EmptyUtil.isNotEmpty(tradePreActionResultVo) && EmptyUtil.isNotEmpty(tradePreActionResultVo.getTradingGoodsVoList())) {
            tradePreActionResultVo.getTradingGoodsVoList().forEach(item -> {
                String skuName = Optional.ofNullable(item.getGoodsSku()).map(GoodsSkuDto::getGoodsSkuName).orElse(null);
                String coverImg = Optional.ofNullable(item.getGoodsSku()).map(GoodsSkuDto::getCoverImg).orElse(item.getGoodsInfo().getCoverImg());
                BigDecimal salePrice = Optional.ofNullable(item.getGoodsSku()).map(GoodsSkuDto::getSalePrice).orElse(item.getGoodsInfo().getSalePrice());
                TradePreviewGoods tradePreviewGoods = TradePreviewGoods.builder().goodsName(item.getGoodsInfo().getGoodsName()).goodsSkuName(skuName).coverImg(coverImg).count(item.getCount()).salePrice(salePrice).totalPrice(salePrice.multiply(BigDecimal.valueOf(item.getCount()))).build();
                tradePreviewGoodsList.add(tradePreviewGoods);
                totalGoodsCount.addAndGet(item.getCount());
            });
        }
        // 构建返回对象
        return TradePreviewResp.builder().totalGoodsCount(totalGoodsCount.get()).goodsList(tradePreviewGoodsList).availableCredit(tradePreActionResultVo.getAvailableCredit()).goodsAmount(tradePreActionResultVo.getOrderAmount().getGoodsAmount()).postageAmount(tradePreActionResultVo.getOrderAmount().getPostageAmount()).discountAmount(tradePreActionResultVo.getOrderAmount().getDiscountAmount()).totalAmount(tradePreActionResultVo.getOrderAmount().getTotalAmount()).actualPayAmount(tradePreActionResultVo.getOrderAmount().getActualPayAmount()).tradeToken(IdUtil.fastSimpleUUID()).build();
    }

    @Override
    public TradeSubmitResp submitOrder(TradeSubmitReq req) {
        String tradeToken = req.getTradeToken();
        if (EmptyUtil.isEmpty(tradeToken)) {
            throw BEBuilder.exception("交易Token不能为空！");
        }
        String tokenKey = TRADE_MALL_TOKEN_PREFIX + tradeToken;
        if (this.cacheService.existKey(tokenKey, TRADE_CACHE_NAMESPACE)) {
            throw BEBuilder.exception("请勿请重复提交！");
        }
        this.cacheService.cacheObject(tokenKey, "1", TOKEN_CACHE_TIMEOUT, TRADE_CACHE_NAMESPACE);
        TradePreActionResultVo tradePreActionResultVo = tradePreAction(req, true);
        TradingOrderAmountVo orderAmount = tradePreActionResultVo.getOrderAmount();
        BigDecimal availableCredit = tradePreActionResultVo.getAvailableCredit();
        List<TradingGoodsVo> tradingGoodsVoList = tradePreActionResultVo.getTradingGoodsVoList();
        // 判断是否使用积分支付
        boolean useCredit = EmptyUtil.isNotEmpty(req.getUseCredit()) && req.getUseCredit();
        if (useCredit) {
            // 比较用户积分和订单金额
            if (availableCredit.compareTo(orderAmount.getActualPayAmount()) < 0) {
                throw BEBuilder.exception("用户积分不足！");
            }
        }

        // 生成订单号
        String orderNo = OrderNoUtil.get22OrderNumber();
        String userId = req.getUserId();
        // 资源预占标记
        boolean stockLocked = false;
        boolean creditFrozen = false;
        boolean couponLocked = false;
        boolean orderCreated = false;
        try {
            // 1.锁定商品库存（失败立即抛异常返回结果）
            this.lockGoodsStock(orderNo, tradingGoodsVoList);
            stockLocked = true;
            // 2.如果是积分支付，冻结积分（失败了，要释放商品库存）
            if (useCredit) {
                this.freezeUserCredit(userId, orderNo, orderAmount.getActualPayAmount());
                creditFrozen = true;
            }
            // 3.优惠券处理，冻结优惠券
            if (EmptyUtil.isNotEmpty(req.getUserCouponIdList())) {
                this.lockCoupon(userId, orderNo, req.getUserCouponIdList());
                couponLocked = true;
            }
            // 4.创建订单
            CreateOrderResp createOrderResp = this.createTradeOrder(req, orderNo, tradingGoodsVoList, orderAmount);
            orderCreated = true;
            //清空购物车
            if (EmptyUtil.isNotEmpty(req.getCartItemIds())) {
                this.tradeAssistService.clearCart(req.getCartItemIds());
            }
            if (isMack) {
                // 如果是mock，直接返回结果，支付状态是已支付
                return this.buildSubmitResp(orderNo, true);
            }
            if (useCredit) {
                // 实扣积分
                this.confirmUserCredit(userId, orderNo, orderAmount.getActualPayAmount());
                // 实扣库存
                this.deductGoodsStock(orderNo, tradingGoodsVoList);
                if (couponLocked) {
                    this.confirmCoupon(userId, orderNo, req.getUserCouponIdList());
                }
                // 如果是积分支付，直接返回结果，支付状态是已支付
                return this.buildSubmitResp(orderNo, true);
            }
            // 缓存待支付的订单信息
            TradingOrderInfoVo tradingOrderInfoVo = TradingOrderInfoVo.builder().orderNo(orderNo).orderId(createOrderResp.getOrderId()).tradingGoodsVoList(tradingGoodsVoList).orderAmount(orderAmount).tradeType(TradeTypeEnum.MALL.getCode()).userCouponIdList(req.getUserCouponIdList()).build();
            this.cacheService.cacheObject(TRADE_MALL_ORDER_PREFIX + createOrderResp.getOrderId(), tradingOrderInfoVo, ORDER_INFO_CACHE_TIMEOUT, TRADE_CACHE_NAMESPACE);
            // 缓存预支付信息
            this.cachePrePayment(orderNo, tradingGoodsVoList, orderAmount, req);
            // 发送延时取消订单的MQ消息
            this.tradeAssistService.sendDelayCloseOrderMQ(createOrderResp.getOrderId());
            return this.buildSubmitResp(orderNo, false);
        } catch (Exception e) {
            // 异常时回滚已预占的资源
            log.error("确认下单失败: orderNo={}, userId={}, error={}", orderNo, userId, e.getMessage(), e);
            this.rollbackResources(orderNo, tradingGoodsVoList, req.getUserCouponIdList(), stockLocked, orderCreated, creditFrozen, couponLocked, userId, orderAmount);
            throw e;
        } finally {
            // 清除交易Token缓存
            this.cacheService.removeKey(tokenKey, TRADE_CACHE_NAMESPACE);
        }
    }


    @Override
    public BaseResult<?> cannelOrderByWaitPay(TradeCannelReq req) {
        TradingOrderInfoVo tradingOrderInfoVo = this.cacheService.queryByKey(TRADE_MALL_ORDER_PREFIX + req.getOrderId(), TRADE_CACHE_NAMESPACE);
        if (EmptyUtil.isEmpty(tradingOrderInfoVo)) {
            if (EmptyUtil.isEmpty(req.getOrderId())) {
                return BRBuilder.failResult().setMsg("订单ID不能为空！");
            }
            OrderFullDetailResp orderFullDetail = this.orderInfoApi.getOrderFullDetailByOrderId(req.getOrderId());
            if (EmptyUtil.isEmpty(orderFullDetail)) {
                return BRBuilder.failResult().setMsg("订单数据错误！");
            }
            CancelOrderReq cancelOrderReq = CancelOrderReq.builder().orderNo(tradingOrderInfoVo.getOrderNo()).userId(req.getUserId()).cancelRemark(req.getCancelReason()).build();
            BaseResult<?> cancelResult = this.orderInfoApi.cancelOrder(cancelOrderReq);
            if (!cancelResult.getSuccess()) {
                return cancelResult;
            }
            List<OrderGoodsDto> orderGoodsList = orderFullDetail.getOrderGoodsList();
            if (EmptyUtil.isNotEmpty(orderGoodsList)) {
                List<TradingGoodsVo> tradingGoodsVoList = new ArrayList<>();
                orderGoodsList.forEach(orderGoods -> {
                    GoodsInfoDto goodsInfo = this.goodsInfoApi.detail(orderGoods.getGoodsId());
                    GoodsSkuDto goodsSku = this.goodsInfoApi.querySkuById(orderGoods.getGoodsSkuId());
                    tradingGoodsVoList.add(TradingGoodsVo.builder().count(orderGoods.getGoodsCount()).goodsInfo(goodsInfo).goodsSku(goodsSku).build());
                });
                // 释放商品库存
                this.releaseGoodsStock(tradingOrderInfoVo.getOrderNo(), tradingGoodsVoList);
            }
            OrderAmountDto orderAmountDto = orderFullDetail.getOrderAmountDto();
            if (EmptyUtil.isNotEmpty(orderAmountDto) && EmptyUtil.isNotEmpty(orderAmountDto.getUserCouponId())) {
                List<String> userCouponIdList = Arrays.asList(orderAmountDto.getUserCouponId().split(","));
                // 释放优惠券
                this.releaseCoupon(tradingOrderInfoVo.getUserId(), tradingOrderInfoVo.getOrderNo(), userCouponIdList);
            }
        } else {
            CancelOrderReq cancelOrderReq = CancelOrderReq.builder().orderNo(tradingOrderInfoVo.getOrderNo()).userId(req.getUserId()).cancelRemark(req.getCancelReason()).build();
            BaseResult<?> cancelResult = this.orderInfoApi.cancelOrder(cancelOrderReq);
            if (!cancelResult.getSuccess()) {
                return cancelResult;
            }
            // 释放商品库存
            this.releaseGoodsStock(tradingOrderInfoVo.getOrderNo(), tradingOrderInfoVo.getTradingGoodsVoList());
            // 释放优惠券
            this.releaseCoupon(tradingOrderInfoVo.getUserId(), tradingOrderInfoVo.getOrderNo(), tradingOrderInfoVo.getUserCouponIdList());
            // 清除待支付订单缓存
            this.cacheService.removeKey(TRADE_MALL_ORDER_PREFIX + tradingOrderInfoVo.getOrderId(), TRADE_CACHE_NAMESPACE);
        }
        return BRBuilder.successResult();
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        TradingOrderInfoVo tradingOrderInfoVo = this.cacheService.queryByKey(TRADE_MALL_ORDER_PREFIX + paySuccessCallback.getOrderNo(), TRADE_CACHE_NAMESPACE);
        // 实扣库存
        this.deductGoodsStock(paySuccessCallback.getOrderNo(), tradingOrderInfoVo.getTradingGoodsVoList());
        // 实扣优惠券
        this.confirmCoupon(tradingOrderInfoVo.getUserId(), paySuccessCallback.getOrderNo(), tradingOrderInfoVo.getUserCouponIdList());
        // 清除待支付订单缓存
        this.cacheService.removeKey(TRADE_MALL_ORDER_PREFIX + paySuccessCallback.getOrderNo(), TRADE_CACHE_NAMESPACE);
        return BRBuilder.successResult();
    }


    /**
     * 从请求中获取商品列表
     */
    private List<TradeGoods> getListFromReq(TradePreviewReq req) {
        TradeGoods goods = req.getGoods();
        List<TradeGoods> goodsList = req.getGoodsList();
        if (EmptyUtil.isEmpty(goods) && EmptyUtil.isEmpty(goodsList) && EmptyUtil.isEmpty(req.getCartItemIds())) {
            throw BEBuilder.exception("商品信息不能为空！");
        }
        if (EmptyUtil.isNotEmpty(goods) && EmptyUtil.isNotEmpty(goodsList) && EmptyUtil.isNotEmpty(req.getCartItemIds())) {
            throw BEBuilder.exception("单商品下单，批量商品下单，购物车下单不能同时存在！");
        }
        List<TradeGoods> newGoodsList = new ArrayList<>();
        if (EmptyUtil.isNotEmpty(goods)) {
            newGoodsList.add(goods);
        }
        if (EmptyUtil.isNotEmpty(goodsList)) {
            newGoodsList.addAll(goodsList);
        }
        if (EmptyUtil.isNotEmpty(req.getCartItemIds())) {
            Map<String, List<?>> inParam = new HashMap<>();
            inParam.put("cartItemId", req.getCartItemIds());
            SearchRequest<CartItemReq> searchRequest = SearchRequest.<CartItemReq>builder().inParams(inParam).build();
            List<CartItemResp> cartItemList = this.cartItemApi.queryList(searchRequest);
            if (EmptyUtil.isEmpty(cartItemList)) {
                throw BEBuilder.exception("购物车数据错误！");
            }
            cartItemList.forEach(cartItem -> {
                TradeGoods tradeGoods = TradeGoods.builder().goodsId(cartItem.getGoodsId()).goodsSkuId(cartItem.getGoodsSkuId()).count(cartItem.getCount()).build();
                newGoodsList.add(tradeGoods);
            });
        }
        return newGoodsList;
    }

    /**
     * 交易预处理
     *
     * @return 交易预处理结果
     */
    private TradePreActionResultVo tradePreAction(TradePreviewReq req, boolean checkUserValue) {
        List<TradeGoods> goodsList = getListFromReq(req);
        String userId = req.getUserId();
        String addressId = req.getAddressId();
        List<String> couponIdList = req.getUserCouponIdList();
        // 获取用户可用积分
        BigDecimal availableCredit = BigDecimal.ZERO;
        if (checkUserValue) {
            UserValueDto userValueDto = this.userValueApi.queryById(userId);
            availableCredit = Optional.ofNullable(userValueDto).map(UserValueDto::getAvailableCredit).orElse(BigDecimal.ZERO);
        }
        // 转换为TradingGoodsVo
        List<TradingGoodsVo> tradingGoodsVoList = this.convertToTradingGoodsVo(goodsList);
        UserAddressDto userAddressDto = null;
        if (EmptyUtil.isNotEmpty(addressId)) {
            userAddressDto = this.userAddressApi.queryById(addressId);
            if (EmptyUtil.isEmpty(userAddressDto)) {
                throw BEBuilder.exception("收货地址不存在！");
            }
        }
        // 计算订单金额
        TradingOrderAmountVo orderAmount = this.calculateOrderAmount(tradingGoodsVoList, userAddressDto, couponIdList);
        return TradePreActionResultVo.builder().tradingGoodsVoList(tradingGoodsVoList).availableCredit(availableCredit).userAddress(userAddressDto).orderAmount(orderAmount).build();
    }

    /**
     * 创建预支付信息
     * 根据商品信息和订单金额信息，调用支付系统生成预支付信息
     *
     * @param tradingGoodsVoList   商品列表
     * @param tradingOrderAmountVo 订单金额信息
     */
    private void cachePrePayment(String orderNo, List<TradingGoodsVo> tradingGoodsVoList, TradingOrderAmountVo tradingOrderAmountVo, TradeSubmitReq req) {
        PrePaymentVo prePaymentReq = PrePaymentVo.builder().userId(req.getUserId()).thirdAccount(req.getThirdAccount()).orderNo(orderNo).actualPayAmount(tradingOrderAmountVo.getActualPayAmount()).build();
        GoodsInfoDto goodsInfo = tradingGoodsVoList.getFirst().getGoodsInfo();
        GoodsSkuDto goodsSku = tradingGoodsVoList.getFirst().getGoodsSku();
        String goodsName = goodsInfo.getGoodsName();
        if (EmptyUtil.isNotEmpty(goodsSku)) {
            goodsName = goodsName.trim() + " " + goodsSku.getGoodsSkuName().trim();
        }
        String goodsDesc = goodsName.trim() + " 等 共计：" + tradingGoodsVoList.size() + "种商品";
        prePaymentReq.setOrderDesc(goodsDesc);
        this.cacheService.cacheObject(PAYMENT_ORDER_INFO_PREFIX + orderNo, prePaymentReq, PRE_PAYMENT_CACHE_TIMEOUT, PAYMENT_CACHE_NAMESPACE);
    }

    private TradingOrderAmountVo calculateOrderAmount(List<TradingGoodsVo> tradingGoodsVoList, UserAddressDto userAddress, List<String> couponIdList) {
        BigDecimal goodsAmount = this.calculateGoodsAmount(tradingGoodsVoList);
        BigDecimal postageAmount = this.calculatePostageAmount(userAddress);
        CalculateCouponAmountResultVo calculateCouponAmountResultVo = this.calculateCouponAmount(couponIdList);
        BigDecimal totalAmount = goodsAmount.add(postageAmount);
        BigDecimal actualPayAmount = totalAmount.subtract(calculateCouponAmountResultVo.getDiscountAmount());
        return TradingOrderAmountVo.builder().goodsAmount(goodsAmount).postageAmount(postageAmount).discountAmount(calculateCouponAmountResultVo.getDiscountAmount()).totalAmount(totalAmount).actualPayAmount(actualPayAmount).userCouponId(calculateCouponAmountResultVo.getUserCouponId()).discountName(calculateCouponAmountResultVo.getCouponName()).build();
    }

    /**
     * 将TradeGoods转换为TradingGoodsVo
     * 并校验商品信息、SKU信息、同一商家、库存
     *
     * @param goodsList 商品列表
     * @return 转换后的商品列表
     */
    private List<TradingGoodsVo> convertToTradingGoodsVo(List<TradeGoods> goodsList) {
        if (EmptyUtil.isEmpty(goodsList)) {
            throw BEBuilder.exception("商品列表不能为空！");
        }
        if (goodsList.size() > 100) {
            throw BEBuilder.exception("商品数量超过100！");
        }
        List<TradingGoodsVo> tradingGoodsVoList = new ArrayList<>();
        // 用于校验同一商家
        String firstMerchantId = null;
        boolean isFirstGoods = true;
        for (TradeGoods goods : goodsList) {
            GoodsInfoDto goodsInfo = this.goodsInfoApi.queryByIdOptimize(goods.getGoodsId(), new String[]{"goodsId", "goodsName", "salePrice", "surplusStock", "merchantId", "merchantName", "saleFlag"});
            if (goodsInfo == null) {
                throw BEBuilder.exception("商品信息错误！");
            }
            if (1 != goodsInfo.getSaleFlag()) {
                throw BEBuilder.exception("商品[" + goodsInfo.getGoodsName() + "]已下架！");
            }
            // 校验同一商家（merchantId可能为空）
            String currentMerchantId = goodsInfo.getMerchantId();
            if (isFirstGoods) {
                firstMerchantId = currentMerchantId;
                isFirstGoods = false;
            } else if (!Objects.equals(firstMerchantId, currentMerchantId)) {
                throw BEBuilder.exception("不支持跨商家下单，请分开下单！");
            }
            TradingGoodsVo tradingGoodsVo = TradingGoodsVo.builder().goodsInfo(goodsInfo).count(goods.getCount()).build();
            if (EmptyUtil.isNotEmpty(goods.getGoodsSkuId())) {
                GoodsSkuDto goodsSku = this.goodsInfoApi.querySkuById(goods.getGoodsSkuId());
                if (goodsSku == null) {
                    throw BEBuilder.exception("商品SKU信息错误！");
                }
                if (EmptyUtil.isEmpty(goodsSku.getSalePrice())) {
                    throw BEBuilder.exception("商品SKU价格未设置！");
                }
                // 校验SKU库存
                Integer surplusStock = goodsSku.getSurplusStock();
                if (surplusStock == null || surplusStock < goods.getCount()) {
                    throw BEBuilder.exception("商品[" + goodsInfo.getGoodsName() + "]库存不足！");
                }
                tradingGoodsVo.setGoodsSku(goodsSku);
            } else {
                // 校验商品库存（无SKU时）
                Integer surplusStock = goodsInfo.getSurplusStock();
                if (surplusStock == null || surplusStock < goods.getCount()) {
                    throw BEBuilder.exception("商品[" + goodsInfo.getGoodsName() + "]库存不足！");
                }
            }
            tradingGoodsVoList.add(tradingGoodsVo);
        }
        return tradingGoodsVoList;
    }

    /**
     * 计算商品金额
     *
     * @param tradingGoodsVoList 商品列表
     * @return 商品金额
     */
    private BigDecimal calculateGoodsAmount(List<TradingGoodsVo> tradingGoodsVoList) {
        final BigDecimal[] goodsAmountTemp = new BigDecimal[]{BigDecimal.ZERO};
        tradingGoodsVoList.forEach(tradingGoodsVo -> {
            if (EmptyUtil.isEmpty(tradingGoodsVo.getGoodsSku())) {
                goodsAmountTemp[0] = goodsAmountTemp[0].add(tradingGoodsVo.getGoodsInfo().getSalePrice().multiply(BigDecimal.valueOf(tradingGoodsVo.getCount())));
            } else {
                goodsAmountTemp[0] = goodsAmountTemp[0].add(tradingGoodsVo.getGoodsSku().getSalePrice().multiply(BigDecimal.valueOf(tradingGoodsVo.getCount())));
            }
        });
        return goodsAmountTemp[0];
    }

    /**
     * 计算运费
     *
     * @param userAddress 收货地址
     * @return 运费金额
     */
    private BigDecimal calculatePostageAmount(UserAddressDto userAddress) {
        if (EmptyUtil.isEmpty(userAddress)) {
            return BigDecimal.ZERO;
        }
        // 待完善
        return BigDecimal.ZERO;
    }

    /**
     * 计算优惠金额
     *
     * @param couponIdList 优惠券ID列表
     * @return 优惠金额
     */
    private CalculateCouponAmountResultVo calculateCouponAmount(List<String> couponIdList) {
        CalculateCouponAmountResultVo calculateCouponAmountResultVo = new CalculateCouponAmountResultVo().setDiscountAmount(BigDecimal.ZERO);
        if (EmptyUtil.isEmpty(couponIdList)) {
            return calculateCouponAmountResultVo;
        }
        // 待完善
        return calculateCouponAmountResultVo;
    }

    /**
     * 锁定商品库存
     * 调用商品服务批量锁定库存，失败则抛出异常
     *
     * @param orderNo            订单号
     * @param tradingGoodsVoList 商品列表
     */
    private void lockGoodsStock(String orderNo, List<TradingGoodsVo> tradingGoodsVoList) {
        OrderGoodsStockOptVo orderGoodsStockOptVo = createOrderGoodsStockOptVo(orderNo, tradingGoodsVoList);
        BaseResult<?> result = this.goodsInfoApi.lockStock(orderGoodsStockOptVo);
        if (!result.getSuccess()) {
            log.error("锁定库存失败: orderNo={}, msg={}", orderNo, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "锁定库存失败！");
        }
        log.debug("锁定库存成功: orderNo={}, goodsCount={}", orderNo, tradingGoodsVoList.size());
    }

    /**
     * 实扣商品库存
     * 调用商品服务批量扣减库存
     *
     * @param orderNo            订单号
     * @param tradingGoodsVoList 商品列表
     */
    private void deductGoodsStock(String orderNo, List<TradingGoodsVo> tradingGoodsVoList) {
        OrderGoodsStockOptVo orderGoodsStockOptVo = createOrderGoodsStockOptVo(orderNo, tradingGoodsVoList);
        BaseResult<?> result = this.goodsInfoApi.deductStock(orderGoodsStockOptVo);
        if (!result.getSuccess()) {
            log.error("实扣库存失败: orderNo={}, msg={}", orderNo, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "实扣库存失败！");
        }
        log.debug("实扣库存成功: orderNo={}, goodsCount={}", orderNo, tradingGoodsVoList.size());
    }

    /**
     * 释放商品库存
     * 调用商品服务批量释放库存
     *
     * @param orderNo            订单号
     * @param tradingGoodsVoList 商品列表
     */
    private void releaseGoodsStock(String orderNo, List<TradingGoodsVo> tradingGoodsVoList) {
        OrderGoodsStockOptVo orderGoodsStockOptVo = createOrderGoodsStockOptVo(orderNo, tradingGoodsVoList);
        BaseResult<?> result = this.goodsInfoApi.releaseStock(orderGoodsStockOptVo);
        if (!result.getSuccess()) {
            log.warn("释放库存失败: orderNo={}, msg={}", orderNo, result.getMsg());
        } else {
            log.debug("释放库存成功: orderNo={}, goodsCount={}", orderNo, tradingGoodsVoList.size());
        }
    }

    /**
     * 创建OrderGoodsStockOptVo
     *
     * @param orderNo            订单号
     * @param tradingGoodsVoList 商品列表
     * @return 订单商品库存操作vo
     */
    private OrderGoodsStockOptVo createOrderGoodsStockOptVo(String orderNo, List<TradingGoodsVo> tradingGoodsVoList) {
        OrderGoodsStockOptVo orderGoodsStockOptVo = new OrderGoodsStockOptVo();
        orderGoodsStockOptVo.setOrderNo(orderNo);
        List<GoodsStockVo> stockOptList = tradingGoodsVoList.stream().map(goods -> GoodsStockVo.builder().goodsId(goods.getGoodsInfo().getGoodsId()).goodsSkuId(EmptyUtil.isNotEmpty(goods.getGoodsSku()) ? goods.getGoodsSku().getGoodsSkuId() : null).count(goods.getCount()).build()).collect(Collectors.toList());
        orderGoodsStockOptVo.setGoodsStockOptVoList(stockOptList);
        return orderGoodsStockOptVo;
    }

    /**
     * 冻结用户积分
     * 调用用户服务冻结积分，失败则抛出异常
     *
     * @param userId  用户ID
     * @param orderNo 订单号
     * @param amount  冻结金额
     */
    private void freezeUserCredit(String userId, String orderNo, BigDecimal amount) {
        UserValueChangeReq req = UserValueChangeReq.builder().userId(userId).type(0) // 0:积分
                .amount(amount).bizType("Order").bizId(orderNo).changeCase("确认下单-冻结积分").build();
        try {
            BaseResult<?> result = this.userValueApi.freezeValue(req);
            if (!result.getSuccess()) {
                log.error("冻结积分失败: userId={}, bizType={}, bizId={}, changeCase={}, amount={}, msg={}", userId, "TRADE", orderNo, "确认下单-冻结积分", amount, result.getMsg());
                throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "冻结积分失败！");
            }
            log.debug("冻结积分成功: userId={}, bizType={}, bizId={}, changeCase={}, amount={}", userId, "TRADE", orderNo, "确认下单-冻结积分", amount);
        } catch (Exception e) {
            log.error("冻结积分异常: userId={}, bizType={}, bizId={}, changeCase={}, amount={}", userId, "TRADE", orderNo, "确认下单-冻结积分", amount, e);
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(e.getMessage()) ? e.getMessage() : "冻结积分失败！");
        }
    }

    /**
     * 实扣用户积分
     * 调用用户服务确认扣除已冻结的积分
     *
     * @param userId  用户ID
     * @param orderNo 订单号
     * @param amount  扣除金额
     */
    private void confirmUserCredit(String userId, String orderNo, BigDecimal amount) {
        UserValueChangeReq req = UserValueChangeReq.builder().userId(userId).type(0) // 0:积分
                .amount(amount).bizType("Order").bizId(orderNo).changeCase("确认下单-实扣积分").build();
        BaseResult<?> result = this.userValueApi.confirmValue(req);
        if (!result.getSuccess()) {
            log.error("实扣积分失败: userId={}, bizType={}, bizId={}, changeCase={}, amount={}, msg={}", userId, "TRADE", orderNo, "确认下单-实扣积分", amount, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "实扣积分失败！");
        }
        log.debug("实扣积分成功: userId={}, bizType={}, bizId={}, changeCase={}, amount={}", userId, "TRADE", orderNo, "确认下单-实扣积分", amount);
    }

    /**
     * 释放用户积分
     * 调用用户服务释放已冻结的积分
     *
     * @param userId  用户ID
     * @param orderNo 订单号
     * @param amount  释放金额
     */
    private void releaseUserCredit(String userId, String orderNo, BigDecimal amount) {
        UserValueChangeReq req = UserValueChangeReq.builder().userId(userId).type(0) // 0:积分
                .amount(amount).bizType("Order").bizId(orderNo).changeCase("下单失败-释放积分").build();
        BaseResult<?> result = this.userValueApi.releaseValue(req);
        if (!result.getSuccess()) {
            log.warn("释放积分失败: userId={}, bizType={}, bizId={}, changeCase={}, amount={}, msg={}", userId, "TRADE", orderNo, "下单失败-释放积分", amount, result.getMsg());
        } else {
            log.debug("释放积分成功: userId={}, bizType={}, bizId={}, changeCase={}, amount={}", userId, "TRADE", orderNo, "下单失败-释放积分", amount);
        }
    }

    /**
     * 冻结优惠券
     * 预留方法，待实现
     *
     * @param userId       用户ID
     * @param orderNo      订单号
     * @param couponIdList 优惠券ID列表
     */
    private void lockCoupon(String userId, String orderNo, List<String> couponIdList) {
        // 待实现：调用优惠券服务锁定优惠券
        log.debug("冻结优惠券: userId={}, orderNo={}, couponIdList={}", userId, orderNo, couponIdList);
    }

    private void confirmCoupon(String userId, String orderNo, List<String> couponIdList) {
        // 待实现：调用优惠券服务确认优惠券
        log.debug("确认优惠券: userId={}, orderNo={}, couponIdList={}", userId, orderNo, couponIdList);
    }

    private void releaseCoupon(String userId, String orderNo, List<String> couponIdList) {
        // 待实现：调用优惠券服务释放优惠券
        log.debug("释放优惠券: userId={}, orderNo={}, couponIdList={}", userId, orderNo, couponIdList);
    }

    /**
     * 创建交易订单
     * 调用订单服务创建订单
     *
     * @param req                请求参数
     * @param orderNo            订单号
     * @param tradingGoodsVoList 商品列表
     * @param orderAmount        订单金额信息
     */
    private CreateOrderResp createTradeOrder(TradeSubmitReq req, String orderNo, List<TradingGoodsVo> tradingGoodsVoList, TradingOrderAmountVo orderAmount) {
        // 获取商家信息（取第一个商品的商家信息）
        GoodsInfoDto firstGoods = tradingGoodsVoList.getFirst().getGoodsInfo();
        // 构建商品列表
        List<OrderGoodsItem> goodsItemList = this.convertToOrderGoodsItemList(tradingGoodsVoList);
        // 计算商品总数量
        int goodsCount = tradingGoodsVoList.stream().mapToInt(TradingGoodsVo::getCount).sum();
        // 判断支付状态和支付类型
        boolean useCredit = EmptyUtil.isNotEmpty(req.getUseCredit()) && req.getUseCredit();
        Integer payStatus = isMack ? PayStatusEnum.PAID.getValue() : useCredit ? PayStatusEnum.PAID.getValue() : PayStatusEnum.WAITING.getValue(); // 积分支付已支付，在线支付待支付
        String payType = useCredit ? PayTypeEnum.CREDIT.getCode() : PayTypeEnum.WECHAT.getCode(); // 默认微信支付
        // 判断配送方式
        Integer dispatchType = this.determineDispatchType(req);
        // 构建创建订单请求
        CreateOrderReq createOrderReq = CreateOrderReq.builder().orderNo(orderNo).userId(req.getUserId())
                .userThirdAccount(req.getUserThirdAccount()).userPhone(req.getUserPhone()).userName(req.getUserName()).dispatchType(dispatchType).payType(payType).payStatus(payStatus).orderSource(OrderSourceEnum.ONLINE_STORE.getCode()) // 线上商城
                .orderType(OrderTypeEnum.ONLINE.getCode()) // 线上
                .clientType(Optional.ofNullable(req.getClientType()).orElse(ClientTypeEnum.MINI_PROGRAM.getCode())) // 小程序
                .merchantId(firstGoods.getMerchantId()).merchantName(firstGoods.getMerchantName()).agentId(firstGoods.getAgentId()).agentName(firstGoods.getAgentName()).userCouponId(orderAmount.getUserCouponId()).discountName(orderAmount.getDiscountName()).goodsAmount(orderAmount.getGoodsAmount()).discountAmount(orderAmount.getDiscountAmount()).postageAmount(orderAmount.getPostageAmount()).totalAmount(orderAmount.getTotalAmount()).actualPayAmount(orderAmount.getActualPayAmount()).discountAfterAmount(orderAmount.getDiscountAfterAmount()).goodsCount(goodsCount).goodsList(goodsItemList).build();
        //货柜信息
        if (EmptyUtil.isNotEmpty(req.getContainerId())) {
            // 货柜配送
            ContainerInfo containerInfo = ContainerInfo.builder().containerId(req.getContainerId()).containerName(req.getContainerName()).build();
            createOrderReq.setContainerInfo(containerInfo);
        }
        //提货点信息
        if (EmptyUtil.isNotEmpty(req.getPickupLocationId())) {
            // 货柜配送
            PickupInfo pickupInfo = PickupInfo.builder().pickupLocationId(req.getPickupLocationId()).pickupLocationName(req.getPickupLocationName()).build();
            createOrderReq.setPickupInfo(pickupInfo);
        }
        BaseResult<CreateOrderResp> result = this.orderInfoApi.createOrder(createOrderReq);
        if (!result.getSuccess()) {
            log.error("创建订单失败: orderNo={}, msg={}", orderNo, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "创建订单失败！");
        }
        log.debug("创建订单成功: orderNo={}, goodsCount={}", orderNo, goodsCount);
        return result.getData();
    }

    /**
     * 转换商品列表为订单商品项列表
     *
     * @param tradingGoodsVoList 交易商品列表
     * @return 订单商品项列表
     */
    private List<OrderGoodsItem> convertToOrderGoodsItemList(List<TradingGoodsVo> tradingGoodsVoList) {
        return tradingGoodsVoList.stream().map(goods -> {
            GoodsInfoDto goodsInfo = goods.getGoodsInfo();
            GoodsSkuDto goodsSku = goods.getGoodsSku();
            OrderGoodsItem item = new OrderGoodsItem().setGoodsId(goodsInfo.getGoodsId()).setGoodsName(goodsInfo.getGoodsName()).setGoodsNo(goodsInfo.getGoodsNo()).setGoodsPic(goodsInfo.getCoverImg()).setGoodsCount(goods.getCount());
            if (EmptyUtil.isNotEmpty(goodsSku)) {
                item.setGoodsSkuId(goodsSku.getGoodsSkuId()).setGoodsSkuName(goodsSku.getGoodsSkuName()).setGoodsSkuNo(goodsSku.getGoodsSkuNo()).setGoodsPrice(goodsSku.getSalePrice());
            } else {
                item.setGoodsPrice(goodsInfo.getSalePrice());
            }
            return item;
        }).collect(Collectors.toList());
    }

    /**
     * 判断配送方式
     *
     * @param req 请求参数
     * @return 配送方式（0自提 1快递 99货柜配送）
     */
    private Integer determineDispatchType(TradeSubmitReq req) {
        if (EmptyUtil.isNotEmpty(req.getContainerId())) {
            return DispatchTypeEnum.CONTAINER.getCode(); // 货柜配送
        } else if (EmptyUtil.isNotEmpty(req.getPickupLocationId())) {
            return DispatchTypeEnum.SELF_PICKUP.getCode(); // 自提
        }
        return DispatchTypeEnum.EXPRESS.getCode(); // 默认自提
    }

    /**
     * 回滚已预占的资源
     * 按照逆序回滚：优惠券 -> 积分 -> 库存
     *
     * @param orderNo            订单号
     * @param tradingGoodsVoList 商品列表
     * @param couponIdList       优惠券ID列表
     * @param stockLocked        库存是否已锁定
     * @param orderCreated       订单是否已创建
     * @param creditFrozen       积分是否已冻结
     * @param couponLocked       优惠券是否已锁定
     * @param userId             用户ID
     * @param orderAmount        订单金额信息
     */
    private void rollbackResources(String orderNo, List<TradingGoodsVo> tradingGoodsVoList, List<String> couponIdList, boolean stockLocked, boolean orderCreated, boolean creditFrozen, boolean couponLocked, String userId, TradingOrderAmountVo orderAmount) {
        log.warn("开始回滚资源: orderNo={}", orderNo);
        // 1. 回滚库存（最优先）
        if (stockLocked) {
            try {
                this.releaseGoodsStock(orderNo, tradingGoodsVoList);
            } catch (Exception e) {
                log.error("回滚库存失败: orderNo={}", orderNo, e);
            }
        }
        // 2. 回滚订单
        if (orderCreated) {
            try {
                this.rollbackOrder(orderNo);
            } catch (Exception e) {
                log.error("回滚订单失败: orderNo={}", orderNo, e);
            }
        }
        // 3. 回滚积分
        if (creditFrozen) {
            try {
                this.releaseUserCredit(userId, orderNo, orderAmount.getActualPayAmount());
            } catch (Exception e) {
                log.error("回滚积分失败: orderNo={}, userId={}", orderNo, userId, e);
            }
        }

        // 4. 回滚优惠券（预留）
        if (couponLocked) {
            try {
                this.releaseCoupon(userId, orderNo, couponIdList);
            } catch (Exception e) {
                log.error("回滚优惠券失败: orderNo={}, userId={}", orderNo, userId, e);
            }
        }

        log.warn("资源回滚完成: orderNo={}", orderNo);
    }

    private void rollbackOrder(String orderNo) {
        BaseResult<?> result = this.orderInfoApi.rollbackOrder(orderNo);
        if (!result.getSuccess()) {
            log.error("回滚订单失败: orderNo={}, msg={}", orderNo, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "回滚订单失败！");
        }
        log.debug("回滚订单: orderNo={}", orderNo);
    }

    /**
     * 构建确认下单响应结果
     *
     * @param orderNo   订单号
     * @param useCredit 是否使用积分支付
     * @return 确认下单响应
     */
    private TradeSubmitResp buildSubmitResp(String orderNo, boolean useCredit) {
        // 积分支付：已支付(2)，在线支付：待支付(0)
        Integer payStatus = useCredit ? PayStatusEnum.PAID.getValue() : PayStatusEnum.WAITING.getValue();
        return TradeSubmitResp.builder().orderNo(orderNo).payStatus(payStatus).build();
    }

}
