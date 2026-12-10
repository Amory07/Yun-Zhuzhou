package com.zhuzhou.yun.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtFilter;
    private final ObjectMapper objectMapper;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/v1/auth/login", "/api/v1/auth/register", "/api/v1/auth/refresh",
                                "/api/v1/pay/notify/**", "/actuator/**",
                                "/doc.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/static/**", "/uploads/**", "/favicon.ico").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/spots/**", "/api/v1/content/**",
                                "/api/v1/search/**", "/api/v1/routes/**", "/api/v1/resources/**",
                                "/api/v1/ext/**", "/api/v1/events").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/events/4", "/api/v1/events/5",
                                "/api/v1/events/4/tickets", "/api/v1/events/5/tickets").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> write(res, ErrorCode.TOKEN_INVALID, "请先登录"))
                        .accessDeniedHandler((req, res, e) -> write(res, ErrorCode.NO_PERMISSION, "无接口访问权限"))
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private void write(jakarta.servlet.http.HttpServletResponse res, ErrorCode code, String message) throws java.io.IOException {
        res.setStatus(code.getHttpStatus());
        res.setContentType("application/json;charset=UTF-8");
        res.getOutputStream().write(objectMapper.writeValueAsBytes(R.fail(code, message)));
    }
}
