package com.mcst.trading.server.service.impl;

import com.mcst.common.enums.pay.PayStatusEnum;
import com.mcst.common.enums.trade.TradeTypeEnum;
import com.mcst.common.vo.payment.PaySuccessCallbackVo;
import com.mcst.common.vo.payment.PrePaymentVo;
import com.mcst.easyfk.cache.api.ICacheService;
import com.mcst.easyfk.core.builders.BEBuilder;
import com.mcst.easyfk.core.builders.BRBuilder;
import com.mcst.easyfk.core.dto.response.BaseResult;
import com.mcst.easyfk.core.utils.common.EmptyUtil;
import com.mcst.easyfk.core.utils.common.MyBeanUtils;
import com.mcst.easyfk.core.utils.common.OrderNoUtil;
import com.mcst.trading.api.request.QuickTradeReq;
import com.mcst.trading.api.response.QuickTradeResp;
import com.mcst.trading.server.service.IQuickTradeService;
import com.mcst.trading.server.vo.QuickTradeOrderVo;
import com.mcst.user.api.IUserValueApi;
import com.mcst.user.api.request.UserValueChangeReq;
import com.mcst.vip.api.IVipOrderApi;
import com.mcst.vip.api.IVipPlanApi;
import com.mcst.vip.api.request.GetPlanPriceByUser;
import com.mcst.vip.api.request.SaveOrderReq;
import com.mcst.vip.api.response.GetPlanPriceByUserResp;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.mcst.common.constance.pay.PayConstance.PAYMENT_CACHE_NAMESPACE;
import static com.mcst.common.constance.pay.PayConstance.PAYMENT_ORDER_INFO_PREFIX;
import static com.mcst.trading.server.constance.TradingConstance.*;

/**
 * 快捷交易服务实现类
 */
@Slf4j
public class QuickTradeServiceImpl implements IQuickTradeService {

    @Resource
    private ICacheService cacheService;

    @Resource
    private IUserValueApi userValueApi;

    @Resource
    @Lazy
    private IVipPlanApi vipPlanApi;

    @Resource
    @Lazy
    private IVipOrderApi vipOrderApi;


    @Override
    public QuickTradeResp submitQuickTrade(QuickTradeReq req) {
        // 1. 校验交易类型
        String tradeType = req.getTradeType();
        validateTradeType(tradeType);
        QuickTradeOrderVo quickTradeOrderVo = MyBeanUtils.copyBean(req, QuickTradeOrderVo.class);
        // 2. 校验参数并获取支付金额
        BigDecimal payAmount = getPayAmount(req, quickTradeOrderVo);
        quickTradeOrderVo.setPayAmount(payAmount);
        // 3. 生成订单号
        String orderNo = OrderNoUtil.get22OrderNumber();
        // 4. 构建交易描述
        String orderDesc = buildOrderDesc(req);
        // 5. 缓存交易信息（用于回调时处理）
        this.cacheService.cacheObject(QUICK_ORDER_PREFIX + orderNo, quickTradeOrderVo, ORDER_INFO_CACHE_TIMEOUT, TRADE_CACHE_NAMESPACE);
        // 6. 缓存预支付信息（供支付服务读取）
        PrePaymentVo prePayment = PrePaymentVo.builder().userId(req.getUserId()).thirdAccount(req.getThirdAccount()).orderNo(orderNo).actualPayAmount(payAmount).orderDesc(orderDesc).tradeType(tradeType).build();
        this.cacheService.cacheObject(PAYMENT_ORDER_INFO_PREFIX + orderNo, prePayment, PRE_PAYMENT_CACHE_TIMEOUT, PAYMENT_CACHE_NAMESPACE);
        log.debug("快捷交易订单创建成功: orderNo={}, userId={}, tradeType={}, payAmount={}", orderNo, req.getUserId(), tradeType, payAmount);
        // 7. 返回待支付状态
        return QuickTradeResp.builder().orderNo(orderNo).payStatus(PayStatusEnum.WAITING.getValue()).build();
    }

    @Override
    public BaseResult<?> paySuccessAction(PaySuccessCallbackVo paySuccessCallback) {
        String orderNo = paySuccessCallback.getOrderNo();
        // 1. 获取缓存的交易信息
        QuickTradeOrderVo orderInfo = this.cacheService.queryByKey(QUICK_ORDER_PREFIX + orderNo, TRADE_CACHE_NAMESPACE);
        if (EmptyUtil.isEmpty(orderInfo)) {
            log.warn("快捷交易回调-订单信息不存在: orderNo={}", orderNo);
            return BRBuilder.failResult("订单信息不存在");
        }

        String tradeType = orderInfo.getTradeType();
        log.debug("快捷交易支付成功回调: orderNo={}, tradeType={}, userId={}", orderNo, tradeType, orderInfo.getUserId());

        try {
            // 2. 根据交易类型执行不同的充值逻辑
            if (TradeTypeEnum.CREDIT.getCode().equals(tradeType)) {
                addUserCredit(orderNo, orderInfo);
            } else if (TradeTypeEnum.BALANCE.getCode().equals(tradeType)) {
                addUserBalance(orderNo, orderInfo);
            } else if (TradeTypeEnum.MEMBER.getCode().equals(tradeType)) {
                activateMembership(orderNo, orderInfo);
            } else if (TradeTypeEnum.PRODUCT.getCode().equals(tradeType)) {
                buyProduct(orderNo, orderInfo);
            } else {
                log.warn("未知的快捷交易类型: orderNo={}, tradeType={}", orderNo, tradeType);
            }
            // 3. 清除缓存
            this.cacheService.removeKey(QUICK_ORDER_PREFIX + orderNo, TRADE_CACHE_NAMESPACE);
            log.debug("快捷交易回调处理完成: orderNo={}, tradeType={}", orderNo, tradeType);
            return BRBuilder.successResult();
        } catch (Exception e) {
            log.error("快捷交易回调处理失败: orderNo={}, tradeType={}, error={}", orderNo, tradeType, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据交易类型获取支付金额
     */
    private BigDecimal getPayAmount(QuickTradeReq req, QuickTradeOrderVo quickTradeOrder) {
        String tradeType = req.getTradeType();
        if (TradeTypeEnum.BALANCE.getCode().equals(tradeType) || TradeTypeEnum.CREDIT.getCode().equals(tradeType)) {
            // 余额充值：使用充值金额
            if (EmptyUtil.isEmpty(req.getRechargeAmount()) || req.getRechargeAmount() <= 0) {
                throw BEBuilder.exception("充值金额必须大于0");
            }
            return BigDecimal.valueOf(req.getRechargeAmount());
        } else if (TradeTypeEnum.MEMBER.getCode().equals(tradeType)) {
            GetPlanPriceByUser getPlanPriceByUser = GetPlanPriceByUser.builder().userId(req.getUserId()).planId(req.getVipPlanId()).build();
            GetPlanPriceByUserResp planPriceByUser = this.vipPlanApi.getPlanPriceByUser(getPlanPriceByUser);
            quickTradeOrder.setVipCode(planPriceByUser.getVipCode());
            quickTradeOrder.setVipName(planPriceByUser.getVipName());
            quickTradeOrder.setDays(planPriceByUser.getDays());
            return planPriceByUser.getPrice();
        } else if (TradeTypeEnum.PRODUCT.getCode().equals(tradeType)) {
            // 购买产品：预留，
            throw BEBuilder.exception("购买会员功能暂未开放");
        }
        throw BEBuilder.exception("不支持的交易类型");
    }

    /**
     * 校验交易类型
     */
    private void validateTradeType(String tradeType) {
        if (EmptyUtil.isEmpty(tradeType)) {
            throw BEBuilder.exception("交易类型不能为空");
        }
        if (!TradeTypeEnum.CREDIT.getCode().equals(tradeType) && !TradeTypeEnum.BALANCE.getCode().equals(tradeType) && !TradeTypeEnum.MEMBER.getCode().equals(tradeType) && !TradeTypeEnum.PRODUCT.getCode().equals(tradeType)) {
            throw BEBuilder.exception("不支持的交易类型: " + tradeType);
        }
    }

    /**
     * 构建交易描述
     */
    private String buildOrderDesc(QuickTradeReq req) {
        String tradeType = req.getTradeType();
        if (TradeTypeEnum.CREDIT.getCode().equals(tradeType)) {
            return "积分充值";
        } else if (TradeTypeEnum.BALANCE.getCode().equals(tradeType)) {
            return "余额充值";
        } else if (TradeTypeEnum.MEMBER.getCode().equals(tradeType)) {
            return "升级会员服务";
        } else if (TradeTypeEnum.PRODUCT.getCode().equals(tradeType)) {
            return "购买" + req.getProductCount() + "个" + req.getProductId();
        }
        return "快捷交易";
    }

    /**
     * 增加用户积分
     */
    private void addUserCredit(String orderNo, QuickTradeOrderVo orderInfo) {
        // 购买积分,金额*比例=积分
        BigDecimal creditAmount = BigDecimal.valueOf((long) orderInfo.getRechargeAmount() * AMOUNT_TO_CREDIT_RATIO);
        UserValueChangeReq req = UserValueChangeReq.builder().userId(orderInfo.getUserId()).type(2) // 2:积分
                .amount(creditAmount).bizType("recharge").bizId(orderNo).changeCase("充值积分").build();
        BaseResult<?> result = this.userValueApi.addValue(req);
        if (!result.getSuccess()) {
            log.error("充值积分失败: orderNo={}, userId={}, amount={}, msg={}", orderNo, orderInfo.getUserId(), creditAmount, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : " 充值积分失败");
        }
        log.debug("充值积分成功: orderNo={}, userId={}, amount={}", orderNo, orderInfo.getUserId(), creditAmount);
    }

    /**
     * 增加用户余额
     * 1:1 直接到账，充值多少到账多少
     */
    private void addUserBalance(String orderNo, QuickTradeOrderVo orderInfo) {
        // 余额充值 1:1，充值金额即为到账金额
        BigDecimal balanceAmount = BigDecimal.valueOf(orderInfo.getRechargeAmount());
        UserValueChangeReq req = UserValueChangeReq.builder().userId(orderInfo.getUserId()).type(1) // 1:余额
                .amount(balanceAmount).bizType("recharge").bizId(orderNo).changeCase("充值余额").build();
        BaseResult<?> result = this.userValueApi.addValue(req);
        if (!result.getSuccess()) {
            log.error("余额充值失败: orderNo={}, userId={}, amount={}, msg={}", orderNo, orderInfo.getUserId(), balanceAmount, result.getMsg());
            throw BEBuilder.exception(EmptyUtil.isNotEmpty(result.getMsg()) ? result.getMsg() : "余额充值失败");
        }
        log.debug("余额充值成功: orderNo={}, userId={}, amount={}", orderNo, orderInfo.getUserId(), balanceAmount);
    }

    /**
     * 开通/续费会员
     */
    private void activateMembership(String orderNo, QuickTradeOrderVo orderInfo) {
        SaveOrderReq saveOrderReq = SaveOrderReq.builder().userId(orderInfo.getUserId()).orderNo(orderNo).planId(orderInfo.getVipPlanId()).payPrice(orderInfo.getPayAmount()).payTime(LocalDateTime.now()).build();
        this.vipOrderApi.saveVipOrder(saveOrderReq);
    }

    /**
     * 购买产品
     */
    private void buyProduct(String orderNo, QuickTradeOrderVo orderInfo) {
        // 购买产品功能暂未开放
    }

}
