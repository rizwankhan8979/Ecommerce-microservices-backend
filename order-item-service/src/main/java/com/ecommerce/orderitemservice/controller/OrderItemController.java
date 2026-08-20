package com.ecommerce.orderitemservice.controller;

import com.ecommerce.orderitemservice.dto.OrderItemRequestDto;
import com.ecommerce.orderitemservice.dto.OrderItemResponseDto;
import com.ecommerce.orderitemservice.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orderitem")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    @PostMapping("/add")
    public ResponseEntity<OrderItemResponseDto> addOrderItem(@RequestBody OrderItemRequestDto request) {
        OrderItemResponseDto dto = orderItemService.addOrderItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderItemResponseDto> getOrderItemById(@PathVariable("id") Long id) {
        OrderItemResponseDto dto = orderItemService.getOrderItemById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderItemResponseDto>> getItemsByOrderId(@PathVariable("orderId") Long orderId) {
        List<OrderItemResponseDto> items = orderItemService.getItemsByOrderId(orderId);
        return ResponseEntity.ok(items);
    }

    @PutMapping("/{id}/quantity")
    public ResponseEntity<OrderItemResponseDto> updateQuantity(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity) {
        OrderItemResponseDto dto = orderItemService.updateQuantity(id, quantity);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrderItem(@PathVariable("id") Long id) {
        orderItemService.deleteOrderItem(id);
        return ResponseEntity.ok("OrderItem deleted successfully with id: " + id);
    }
}
