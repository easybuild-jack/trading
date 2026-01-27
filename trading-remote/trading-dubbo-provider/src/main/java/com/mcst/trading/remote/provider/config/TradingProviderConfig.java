package com.mcst.trading.remote.provider.config;

import com.mcst.trading.remote.IMallTradeRemote;
import com.mcst.trading.remote.IQuickTradeRemote;
import com.mcst.trading.remote.ITradeCallbackRemote;
import com.mcst.trading.remote.provider.impl.MallTradeRemoteImpl;
import com.mcst.trading.remote.provider.impl.QuickTradeRemoteImpl;
import com.mcst.trading.remote.provider.impl.TradeCallbackRemoteImpl;
import org.apache.dubbo.config.ServiceConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Dubbo Provider 配置类
 * <p>
 * 通过配置属性 trading.dubbo.provider.enabled=true 控制是否暴露 Dubbo 服务
 * 默认不暴露服务，需要显式开启
 *
 * @author liu yijun
 */
@Configuration
public class TradingProviderConfig {

    @Bean
    public ServiceConfig<IMallTradeRemote> mallTradeRemoteServiceConfig(MallTradeRemoteImpl mallTradeRemote) {
        ServiceConfig<IMallTradeRemote> serviceConfig = new ServiceConfig<>();
        serviceConfig.setInterface(IMallTradeRemote.class);
        serviceConfig.setRef(mallTradeRemote);
        serviceConfig.export();
        return serviceConfig;
    }

    @Bean
    public ServiceConfig<IQuickTradeRemote> quickTradeRemoteServiceConfig(QuickTradeRemoteImpl quickTradeRemote) {
        ServiceConfig<IQuickTradeRemote> serviceConfig = new ServiceConfig<>();
        serviceConfig.setInterface(IQuickTradeRemote.class);
        serviceConfig.setRef(quickTradeRemote);
        serviceConfig.export();
        return serviceConfig;
    }

    @Bean
    public ServiceConfig<ITradeCallbackRemote> tradeCallbackRemoteServiceConfig(TradeCallbackRemoteImpl tradeCallbackRemote) {
        ServiceConfig<ITradeCallbackRemote> serviceConfig = new ServiceConfig<>();
        serviceConfig.setInterface(ITradeCallbackRemote.class);
        serviceConfig.setRef(tradeCallbackRemote);
        serviceConfig.export();
        return serviceConfig;
    }
}
