package com.mcst.trading.server.config;

import com.mcst.trading.api.IMallTradeApi;
import com.mcst.trading.api.IQuickTradeApi;
import com.mcst.trading.api.ITradeCallbackApi;
import com.mcst.trading.server.customer.OrderTimeoutCloseConsumer;
import com.mcst.trading.server.impl.MallTradeApiServerImpl;
import com.mcst.trading.server.impl.QuickTradeApiServerImpl;
import com.mcst.trading.server.impl.TradeCallbackApiServerImpl;
import com.mcst.trading.server.service.IMallTradeService;
import com.mcst.trading.server.service.IQuickTradeService;
import com.mcst.trading.server.service.ITradeCallbackService;
import com.mcst.trading.server.service.impl.MallTradeServiceImpl;
import com.mcst.trading.server.service.impl.QuickTradeServiceImpl;
import com.mcst.trading.server.service.impl.TradeAssistService;
import com.mcst.trading.server.service.impl.TradeCallbackServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 *
 * @author liu yijun
 */
@AutoConfiguration
@EnableConfigurationProperties
public class TradingServerConfig {

    @Bean
    @ConditionalOnMissingBean
    public ITradeCallbackApi tradeCallbackApi() {
        return new TradeCallbackApiServerImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IMallTradeApi mallTradeApi() {
        return new MallTradeApiServerImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IQuickTradeApi quickTradeApi() {
        return new QuickTradeApiServerImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public ITradeCallbackService tradeCallbackService() {
        return new TradeCallbackServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IMallTradeService mallTradeService() {
        return new MallTradeServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IQuickTradeService quickTradeService() {
        return new QuickTradeServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public TradeAssistService tradeAssistService() {
        return new TradeAssistService();
    }


    @Bean
    @ConditionalOnProperty(value = "easyfk.config.mq.rocket.enable-rocket", havingValue = "true")
    public OrderTimeoutCloseConsumer orderTimeoutCloseConsumer() {
        return new OrderTimeoutCloseConsumer();
    }

}
