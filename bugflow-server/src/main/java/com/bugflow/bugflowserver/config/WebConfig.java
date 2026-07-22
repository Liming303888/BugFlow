package com.bugflow.bugflowserver.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebConfig(
            JwtInterceptor jwtInterceptor
    ){

        this.jwtInterceptor = jwtInterceptor;

    }

    @Override
    public void addInterceptors(
            InterceptorRegistry registry
    ){

        registry.addInterceptor(jwtInterceptor)

                .addPathPatterns("/**")

                .excludePathPatterns(

                        "/users/add",

                        "/users/login",

                        "/bugs",

                        "/bugs/**",
// Knife4j
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/favicon.ico",
                        "/"

                );

    }

}