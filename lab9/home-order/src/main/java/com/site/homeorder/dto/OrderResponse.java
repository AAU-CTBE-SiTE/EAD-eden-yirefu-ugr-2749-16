package com.site.homeorder.dto;

public class OrderResponse {

    private Long orderId;
    private String productName;
    private int quantity;
    private CustomerResponse customer;

    public OrderResponse() {
    }

    public OrderResponse(
            Long orderId,
            String productName,
            int quantity,
            CustomerResponse customer) {

        this.orderId = orderId;
        this.productName = productName;
        this.quantity = quantity;
        this.customer = customer;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public CustomerResponse getCustomer() {
        return customer;
    }
}