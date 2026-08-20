package com.ecommerce.orderitemservice.service;

import com.ecommerce.orderitemservice.client.ProductClient;
import com.ecommerce.orderitemservice.dto.OrderItemRequestDto;
import com.ecommerce.orderitemservice.dto.OrderItemResponseDto;
import com.ecommerce.orderitemservice.dto.ProductDto;
import com.ecommerce.orderitemservice.exception.BadRequestException;
import com.ecommerce.orderitemservice.exception.ResourceNotFoundException;
import com.ecommerce.orderitemservice.model.OrderItem;
import com.ecommerce.orderitemservice.repository.OrderItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderItemService {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductClient productClient;

    private OrderItemResponseDto convertToDto(OrderItem item) {
        String productName = "Unknown Product";
        double price = item.getPriceAtPurchase() != null ? item.getPriceAtPurchase() : 0.0;
        try {
            ProductDto product = productClient.getProductById(item.getProductId());
            if (product != null) {
                productName = product.getName();
                if (price == 0.0 && product.getPrice() != null) {
                    price = product.getPrice();
                }
            }
        } catch (Exception e) {
            // Fallback if product service is unavailable
        }
        int qty = item.getQuantity() != null ? item.getQuantity() : 0;
        return new OrderItemResponseDto(
                item.getId(),
                productName,
                price,
                qty,
                price * qty
        );
    }

    public OrderItemResponseDto addOrderItem(OrderItemRequestDto dto) {
        if (dto == null || dto.getOrderId() == null || dto.getProductId() == null) {
            throw new BadRequestException("Order ID and Product ID cannot be null.");
        }
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new BadRequestException("Quantity must be greater than zero.");
        }

        ProductDto product = productClient.getProductById(dto.getProductId());
        if (product == null) {
            throw new ResourceNotFoundException("Product not found with id: " + dto.getProductId());
        }

        OrderItem item = new OrderItem();
        item.setOrderId(dto.getOrderId());
        item.setProductId(dto.getProductId());
        item.setQuantity(dto.getQuantity());
        item.setPriceAtPurchase(product.getPrice());

        OrderItem saved = orderItemRepository.save(item);
        return convertToDto(saved);
    }

    public OrderItemResponseDto getOrderItemById(Long id) {
        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
        return convertToDto(item);
    }

    public List<OrderItemResponseDto> getItemsByOrderId(Long orderId) {
        if (orderId == null) {
            throw new BadRequestException("Order ID cannot be null.");
        }
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        return items.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public OrderItemResponseDto updateQuantity(Long id, Integer newQuantity) {
        if (id == null) {
            throw new BadRequestException("OrderItem ID cannot be null.");
        }
        if (newQuantity == null || newQuantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero.");
        }

        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));

        item.setQuantity(newQuantity);
        OrderItem updated = orderItemRepository.save(item);
        return convertToDto(updated);
    }

    public void deleteOrderItem(Long id) {
        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
        orderItemRepository.delete(item);
    }
}
