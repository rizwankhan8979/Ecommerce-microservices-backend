package com.ecommerce.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "paymentGateway", url = "${payment.service.url:http://localhost:9091}")
public interface PaymentClient {

    @PostMapping("/api/payment/create-order")
    String createPaymentOrder(@RequestBody Map<String, Object> paymentData);

}


