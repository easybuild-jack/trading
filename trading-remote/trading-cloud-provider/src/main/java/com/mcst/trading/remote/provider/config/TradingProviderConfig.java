package com.mcst.trading.remote.provider.config;

import com.mcst.trading.remote.IMallTradeRemote;
import com.mcst.trading.remote.IQuickTradeRemote;
import com.mcst.trading.remote.ITradeCallbackRemote;
import com.mcst.trading.remote.provider.impl.MallTradeRemoteImpl;
import com.mcst.trading.remote.provider.impl.QuickTradeRemoteImpl;
import com.mcst.trading.remote.provider.impl.TradeCallbackRemoteImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Cloud Provider 配置类
 *
 * @author liu yijun
 */
@AutoConfiguration
public class TradingProviderConfig {

    @Bean
    @ConditionalOnMissingBean
    public IMallTradeRemote mallTradeRemote() {
        return new MallTradeRemoteImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public IQuickTradeRemote quickTradeRemote() {
        return new QuickTradeRemoteImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public ITradeCallbackRemote tradeCallbackRemote() {
        return new TradeCallbackRemoteImpl();
    }

}
