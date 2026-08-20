package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.OrderItemClient;
import com.ecommerce.orderservice.client.PaymentClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.UserClient;
import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.exception.BadRequestException;
import com.ecommerce.orderservice.exception.ResourceNotFoundException;
import com.ecommerce.orderservice.model.Orders;
import com.ecommerce.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private OrderItemClient orderItemClient;

    @Autowired
    private PaymentClient paymentClient;


    private OrderResponseDto convertToDto(Orders order) {
        String userName = "Unknown User";
        String userEmail = "Unknown Email";
        try {
            UserDto user = userClient.getUserById(order.getUserId());
            if (user != null) {
                userName = user.getName();
                userEmail = user.getEmail();
            }
        } catch (Exception e) {
            // Fallback if User Service is unavailable
        }

        List<OrderItemDto> itemDtos = new ArrayList<>();
        try {
            List<OrderItemResponseDto> items = orderItemClient.getItemsByOrderId(order.getId());
            if (items != null) {
                itemDtos = items.stream()
                        .map(i -> new OrderItemDto(i.getProductName(), i.getPrice(), i.getQuantity()))
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            // Fallback if OrderItem Service is unavailable
        }

        return new OrderResponseDto(
                order.getId(),
                order.getAmount(),
                order.getStatus(),
                order.getOrderDate(),
                userName,
                userEmail,
                itemDtos
        );
    }

    public OrderResponseDto placeOrder(String userEmail, OrderRequestDto request) {

        if (request.getProductQuantities() == null || request.getProductQuantities().isEmpty()) {
            throw new BadRequestException("Order must contain at least one product.");
        }

        // Validate user existence via Feign (supports numeric ID or Email header)
        UserDto user = null;
        if (userEmail != null && userEmail.contains("@")) {
            user = userClient.getUserByEmail(userEmail.trim());
        } else if (userEmail != null && userEmail.matches("\\d+")) {
            user = userClient.getUserById(Long.parseLong(userEmail.trim()));
        } else if (userEmail != null && !userEmail.isEmpty()) {
            try {
                user = userClient.getUserById(Long.parseLong(userEmail.trim()));
            } catch (Exception e) {
                user = userClient.getUserByEmail(userEmail.trim());
            }
        }

        if (user == null) {
            throw new ResourceNotFoundException("User not found for identifier: " + userEmail);
        }

        Orders order = new Orders();
        order.setUserId(user.getId());
        order.setOrderDate(new Date());
        order.setStatus("Pending");

        Orders savedOrder = orderRepository.save(order);

        double totalAmount = 0.0;
        List<OrderItemDto> itemDtos = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : request.getProductQuantities().entrySet()) {
            Long productId = entry.getKey();
            Integer quantity = entry.getValue();

            ProductDto product = productClient.getProductById(productId);
            if (product == null) {
                throw new ResourceNotFoundException("Product not found with id: " + productId);
            }

            // Create OrderItem via OrderItemClient Feign Call
            OrderItemRequestDto itemReq = new OrderItemRequestDto(savedOrder.getId(), productId, quantity);
            orderItemClient.addOrderItem(itemReq);

            double itemTotal = product.getPrice() * quantity;
            totalAmount += itemTotal;

            itemDtos.add(new OrderItemDto(product.getName(), product.getPrice(), quantity));
        }

        double finalAmount = (request.getTotalAmount() != null && request.getTotalAmount() > 0)
                ? request.getTotalAmount()
                : totalAmount;
        savedOrder.setAmount(finalAmount);
        orderRepository.save(savedOrder);



        // -------------------------------------------------------------
        // 6. Payment Gateway Microservice Call (Razorpay Order Creation)
        // -------------------------------------------------------------
        try {
            Map<String, Object> paymentReq = new HashMap<>();
            paymentReq.put("name", user.getName() != null ? user.getName() : "Customer");
            paymentReq.put("email", user.getEmail());
            paymentReq.put("phoneNumber", "9876543210");
            paymentReq.put("courseName", "Order #" + savedOrder.getId());
            paymentReq.put("amount", savedOrder.getAmount());
            // Calling paymentGateway Microservice via Feign
            String razorpayOrderJson = paymentClient.createPaymentOrder(paymentReq);
            System.out.println("Razorpay Order Created Successfully: " + razorpayOrderJson);
        } catch (Exception e) {
            System.err.println("Warning: Payment Gateway call failed: " + e.getMessage());
        }


        return new OrderResponseDto(
                savedOrder.getId(),
                savedOrder.getAmount(),
                savedOrder.getStatus(),
                savedOrder.getOrderDate(),
                user.getName(),
                user.getEmail(),
                itemDtos
        );
    }

    public List<OrderResponseDto> getAllOrders() {
        List<Orders> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<OrderResponseDto> getOrdersByUser(Long userId) {
        if (userId == null) {
            throw new BadRequestException("User ID cannot be null.");
        }
        List<Orders> orders = orderRepository.findByUserId(userId);
        return orders.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public OrderResponseDto getOrderById(Long id) {
        Orders order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return convertToDto(order);
    }

    public OrderResponseDto updateOrderStatus(Long id, String status) {
        Orders order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        order.setStatus(status);
        Orders updatedOrder = orderRepository.save(order);
        return convertToDto(updatedOrder);
    }
}
