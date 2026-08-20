package com.ecommerce.orderitemservice.dto;

public class OrderItemResponseDto {
    private Long id;
    private String productName;
    private Double price;
    private Integer quantity;
    private Double totalPrice;

    public OrderItemResponseDto() {}
    public OrderItemResponseDto(Long id, String productName, Double price, Integer quantity, Double totalPrice) {
        this.id = id;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
}
