package com.zhuzhou.yun.web.config;

import com.zhuzhou.yun.common.TraceContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${yz.storage.dir:uploads}")
    private String uploadDir;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*").exposedHeaders("Authorization").allowCredentials(true);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String root = java.nio.file.Path.of(uploadDir).toAbsolutePath().normalize().toString();
        var registration = registry.addResourceHandler("/uploads/**").addResourceLocations("file:" + root + "/");
        // 兼容从项目根目录或 yz-web 目录启动 IDEA，图片都能被找到
        for (String candidate : java.util.List.of("backend/yz-web/uploads", "yz-web/uploads")) {
            java.nio.file.Path path = java.nio.file.Path.of(candidate).toAbsolutePath().normalize();
            if (java.nio.file.Files.isDirectory(path) && !path.toString().equals(root)) {
                registration.addResourceLocations("file:" + path + "/");
            }
        }
        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/");
    }

    @Bean
    public OncePerRequestFilter traceFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                    throws ServletException, IOException {
                TraceContext.traceId();
                res.setHeader("X-Trace-Id", TraceContext.traceId());
                chain.doFilter(req, res);
            }
        };
    }
}
