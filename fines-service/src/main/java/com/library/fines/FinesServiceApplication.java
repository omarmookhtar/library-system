package com.library.fines;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FinesServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FinesServiceApplication.class, args);
    }
}
