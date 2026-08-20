package com.ecommerce.orderitemservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class OrderItemServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderItemServiceApplication.class, args);
        System.out.println("Application has been started..");
    }
}
