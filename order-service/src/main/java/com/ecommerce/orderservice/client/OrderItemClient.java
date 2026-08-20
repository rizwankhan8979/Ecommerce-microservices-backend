package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.OrderItemRequestDto;
import com.ecommerce.orderservice.dto.OrderItemResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "order-item-service", url = "${orderitem.service.url:http://localhost:8084}")
public interface OrderItemClient {

    @PostMapping("/orderitem/add")
    OrderItemResponseDto addOrderItem(@RequestBody OrderItemRequestDto request);

    @GetMapping("/orderitem/order/{orderId}")
    List<OrderItemResponseDto> getItemsByOrderId(@PathVariable("orderId") Long orderId);
}
