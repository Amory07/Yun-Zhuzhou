package com.zhuzhou.yun.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI yunZhuzhouApi() {
        return new OpenAPI().info(new Info()
                .title("云-株洲文旅平台接口文档")
                .description("统一响应体 code/message/data/traceId/timestamp；鉴权 Authorization: Bearer {token}")
                .version("1.0.0"));
    }
}
