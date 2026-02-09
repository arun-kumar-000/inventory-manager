package com.example.inventory.config;

import com.example.inventory.security.AccessControlInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AccessControlInterceptor accessControlInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // registry.addInterceptor(accessControlInterceptor)
        // .addPathPatterns("/**") // Intercept all paths
        // .excludePathPatterns("/login", "/logout", "/css/**", "/js/**", "/images/**",
        // "/webjars/**", "/error");
    }
}
