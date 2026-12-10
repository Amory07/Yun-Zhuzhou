package com.zhuzhou.yun.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.zhuzhou.yun")
@MapperScan("com.zhuzhou.yun.domain.mapper")
@EnableScheduling
@EnableAsync
public class YunZhuzhouApplication {
    public static void main(String[] args) {
        SpringApplication.run(YunZhuzhouApplication.class, args);
    }
}
