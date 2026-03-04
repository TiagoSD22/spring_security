package com.poc.csrf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class CsrfPocApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CsrfPocApplication.class, args);
    }
}
