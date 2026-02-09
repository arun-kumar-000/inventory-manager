package com.example.inventory;

import com.example.inventory.security.SpringSecurityAuditorAware;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }

    @Bean
    public org.springframework.data.domain.AuditorAware<String> auditorAware() {
        return new SpringSecurityAuditorAware();
    }
}
