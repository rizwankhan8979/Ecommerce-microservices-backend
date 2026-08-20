package com.ecommerce.orderservice.dto;

import java.util.Date;
import java.util.List;

public class OrderResponseDto {
    private Long id;
    private Double amount;
    private String status;
    private Date orderDate;
    private String userName;
    private String userEmail;
    private List<OrderItemDto> orderItems;

    public OrderResponseDto() {}
    public OrderResponseDto(Long id, Double amount, String status, Date orderDate, String userName, String userEmail, List<OrderItemDto> orderItems) {
        this.id = id;
        this.amount = amount;
        this.status = status;
        this.orderDate = orderDate;
        this.userName = userName;
        this.userEmail = userEmail;
        this.orderItems = orderItems;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public List<OrderItemDto> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItemDto> orderItems) { this.orderItems = orderItems; }
}
