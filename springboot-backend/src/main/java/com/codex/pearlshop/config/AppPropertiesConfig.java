package com.codex.pearlshop.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        MiniAuthProperties.class,
        WechatMiniProperties.class,
        WechatPayProperties.class
})
public class AppPropertiesConfig {
}
