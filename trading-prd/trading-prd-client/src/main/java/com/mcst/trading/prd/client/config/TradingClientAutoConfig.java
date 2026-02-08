package com.mcst.trading.prd.client.config;

import com.mcst.trading.prd.client.controller.MallTradeController;
import com.mcst.trading.prd.client.controller.QuickTradeController;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Trading Client 控制器自动配置类
 *
 * @author Gemini
 */
@AutoConfiguration
public class TradingClientAutoConfig {

    @Bean
    @ConditionalOnMissingBean
    public MallTradeController mallTradeController() {
        return new MallTradeController();
    }

    @Bean
    @ConditionalOnMissingBean
    public QuickTradeController quickTradeController() {
        return new QuickTradeController();
    }
}