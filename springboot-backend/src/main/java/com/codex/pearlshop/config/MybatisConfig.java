package com.codex.pearlshop.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.codex.pearlshop.persistence.mapper")
public class MybatisConfig {
}
