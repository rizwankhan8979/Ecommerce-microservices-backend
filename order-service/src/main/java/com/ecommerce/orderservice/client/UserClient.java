package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service", url = "${user.service.url:http://localhost:8081}")
public interface UserClient {

    @GetMapping("/user/get/{id}")
    UserDto getUserById(@PathVariable("id") Long id);

    @GetMapping("/user/email")
    UserDto getUserByEmail(@RequestParam("email") String email);
}

