package com.mcst.trading.remote.config;


import com.mcst.trading.api.IMallTradeApi;
import com.mcst.trading.api.IQuickTradeApi;
import com.mcst.trading.api.ITradeCallbackApi;
import com.mcst.trading.remote.impl.MallTradeApiDubboImpl;
import com.mcst.trading.remote.impl.QuickTradeApiDubboImpl;
import com.mcst.trading.remote.impl.TradeCallbackDubboImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * @author liu yijun
 */
@AutoConfiguration
public class TradingApiConfig {

    @Bean
    @ConditionalOnMissingBean
    public IMallTradeApi mallTradeApi() {
        return new MallTradeApiDubboImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IQuickTradeApi quickTradeApi() {
        return new QuickTradeApiDubboImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public ITradeCallbackApi tradeCallbackApi() {
        return new TradeCallbackDubboImpl();
    }

}
