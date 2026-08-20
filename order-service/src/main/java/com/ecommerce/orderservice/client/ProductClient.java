package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", url = "${product.service.url:http://localhost:8082}")
public interface ProductClient {

    @GetMapping("/product/get/{id}")
    ProductDto getProductById(@PathVariable("id") Long id);
}
