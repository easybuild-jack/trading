package com.mcst.trading.remote.provider.config;

import com.mcst.trading.remote.IMallTradeRemote;
import com.mcst.trading.remote.IQuickTradeRemote;
import com.mcst.trading.remote.ITradeCallbackRemote;
import com.mcst.trading.remote.provider.impl.MallTradeRemoteImpl;
import com.mcst.trading.remote.provider.impl.QuickTradeRemoteImpl;
import com.mcst.trading.remote.provider.impl.TradeCallbackRemoteImpl;
import org.apache.dubbo.config.ServiceConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Dubbo Provider 配置类
 *
 * @author liu yijun
 */
@AutoConfiguration
public class TradingProviderConfig {

    @Bean
    @ConditionalOnMissingBean
    public ServiceConfig<IMallTradeRemote> mallTradeRemoteServiceConfig(MallTradeRemoteImpl mallTradeRemote) {
        ServiceConfig<IMallTradeRemote> serviceConfig = new ServiceConfig<>();
        serviceConfig.setInterface(IMallTradeRemote.class);
        serviceConfig.setRef(mallTradeRemote);
        serviceConfig.export();
        return serviceConfig;
    }

    @Bean
    @ConditionalOnMissingBean
    public ServiceConfig<IQuickTradeRemote> quickTradeRemoteServiceConfig(QuickTradeRemoteImpl quickTradeRemote) {
        ServiceConfig<IQuickTradeRemote> serviceConfig = new ServiceConfig<>();
        serviceConfig.setInterface(IQuickTradeRemote.class);
        serviceConfig.setRef(quickTradeRemote);
        serviceConfig.export();
        return serviceConfig;
    }

    @Bean
    @ConditionalOnMissingBean
    public ServiceConfig<ITradeCallbackRemote> tradeCallbackRemoteServiceConfig(TradeCallbackRemoteImpl tradeCallbackRemote) {
        ServiceConfig<ITradeCallbackRemote> serviceConfig = new ServiceConfig<>();
        serviceConfig.setInterface(ITradeCallbackRemote.class);
        serviceConfig.setRef(tradeCallbackRemote);
        serviceConfig.export();
        return serviceConfig;
    }
}
