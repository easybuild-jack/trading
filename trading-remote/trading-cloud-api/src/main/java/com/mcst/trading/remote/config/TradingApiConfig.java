package com.mcst.trading.remote.config;


import com.mcst.trading.api.IMallTradeApi;
import com.mcst.trading.api.IQuickTradeApi;
import com.mcst.trading.api.ITradeCallbackApi;
import com.mcst.trading.remote.impl.MallTradeApiScImpl;
import com.mcst.trading.remote.impl.QuickTradeApiScImpl;
import com.mcst.trading.remote.impl.TradeCallbackScImpl;
import com.mcst.trading.remote.properties.TradingApiProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 *
 * @author liu yijun
 */
@AutoConfiguration
@EnableConfigurationProperties(TradingApiProperties.class)
public class TradingApiConfig {

    @Bean
    @ConditionalOnMissingBean
    public IMallTradeApi mallTradeApi() {
        return new MallTradeApiScImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IQuickTradeApi quickTradeApi() {
        return new QuickTradeApiScImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public ITradeCallbackApi tradeCallbackApi() {
        return new TradeCallbackScImpl();
    }

}
