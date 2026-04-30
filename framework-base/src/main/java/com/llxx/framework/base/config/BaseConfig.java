package com.llxx.framework.base.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 基础组件自动配置类
 * 自动扫描并注册权限相关的Bean
 *
 */
@Slf4j
@Configuration
@ComponentScan(basePackages = "com.llxx.framework.base")
public class BaseConfig {
    public BaseConfig() {
        log.info("基础组件自动配置已加载");
    }
}
