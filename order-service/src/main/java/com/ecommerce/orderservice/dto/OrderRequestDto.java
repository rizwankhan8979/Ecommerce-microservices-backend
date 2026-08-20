package com.ecommerce.orderservice.dto;

import java.util.Map;

public class OrderRequestDto {
//    private Long userId;
    private Map<Long, Integer> productQuantities;
    private Double totalAmount;

    public OrderRequestDto() {}
    public OrderRequestDto(Map<Long, Integer> productQuantities, Double totalAmount) {
        //this.userId = userId;
        this.productQuantities = productQuantities;
        this.totalAmount = totalAmount;
    }

    public Map<Long, Integer> getProductQuantities() { return productQuantities; }
    public void setProductQuantities(Map<Long, Integer> productQuantities) { this.productQuantities = productQuantities; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
}
